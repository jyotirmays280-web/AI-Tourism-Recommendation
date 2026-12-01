package com.example.aitourism.service.recommendation;

import com.example.aitourism.entity.Attraction;
import com.example.aitourism.entity.TripPreference;
import com.example.aitourism.repository.AttractionRepository;
import com.example.aitourism.service.data.ExplanationService;
import com.example.aitourism.utils.SourceCitationBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Intelligence Layer.
 * Weighted rule scoring against TripPreference (interest overlap,
 * accessibility fit, family-friendliness, budget-appropriate duration),
 * with ties broken by an LLM-free deterministic secondary sort so results
 * are reproducible for grading/demo purposes. A ChatClient re-rank pass can
 * be layered in later without changing this method's contract.
 */
@Slf4j
@Service
public class AlternateSuggestionService {

    private static final double INTEREST_WEIGHT = 3.0;
    private static final double ACCESSIBILITY_WEIGHT = 2.0;
    private static final double FAMILY_WEIGHT = 1.5;
    private static final double DURATION_FIT_WEIGHT = 1.0;

    private final AttractionRepository attractionRepository;
    private final ExplanationService explanationService;
    private final SourceCitationBuilder sourceCitationBuilder;

    public AlternateSuggestionService(AttractionRepository attractionRepository,
                                      ExplanationService explanationService,
                                      SourceCitationBuilder sourceCitationBuilder) {
        this.attractionRepository = attractionRepository;
        this.explanationService = explanationService;
        this.sourceCitationBuilder = sourceCitationBuilder;
    }

    public record ScoredAttraction(Attraction attraction, double score, String reason, List<String> sourceIds) {
    }

    /**
     * Ranks every attraction in the given destination against the trip
     * preference, highest score first. Callers (ItineraryGeneratorService)
     * decide how many to actually use per day.
     */
    public List<ScoredAttraction> rank(Long destinationId, TripPreference preference) {
        List<Attraction> candidates = attractionRepository.findByDestinationId(destinationId);

        return candidates.stream()
                .map(a -> {
                    double score = score(a, preference);
                    String reason = explanationService.explain(a, preference, score);
                    return new ScoredAttraction(a, score, reason, sourceCitationBuilder.citeAttraction(a));
                })
                .sorted(Comparator.comparingDouble(ScoredAttraction::score).reversed()
                        .thenComparing(sa -> sa.attraction().getName()))
                .toList();
    }

    private double score(Attraction attraction, TripPreference preference) {
        double score = 0.0;

        if (preference.getInterests() != null) {
            long overlap = attraction.getInterestTags().stream()
                    .filter(tag -> preference.getInterests().stream().anyMatch(i -> i.equalsIgnoreCase(tag)))
                    .count();
            score += overlap * INTEREST_WEIGHT;
        }

        boolean hasMobilityNeeds = preference.getMobilityNeeds() != null && !preference.getMobilityNeeds().isEmpty();
        boolean documentedAccessibility = attraction.getAccessibilityNotes() != null
                && !attraction.getAccessibilityNotes().equalsIgnoreCase("Not documented");
        if (hasMobilityNeeds && documentedAccessibility) {
            score += ACCESSIBILITY_WEIGHT;
        }

        if ("FAMILY".equalsIgnoreCase(preference.getTravellerType()) && Boolean.TRUE.equals(attraction.getFamilyFriendly())) {
            score += FAMILY_WEIGHT;
        }

        if (attraction.getIndicativeDurationMinutes() != null) {
            // Mild preference for attractions that leave room for multiple
            // stops per day (<=150 min) over half/full-day commitments.
            if (attraction.getIndicativeDurationMinutes() <= 150) {
                score += DURATION_FIT_WEIGHT;
            }
        }

        return score;
    }

    public Optional<Alternate> suggestAlternate(Attraction original, TripPreference preference,
                                                String constraintReason, List<Long> excludeAttractionIds) {
        return this.rank(original.getDestinationId(), preference).stream()
                .map(ScoredAttraction::attraction)
                .filter(a -> !a.getId().equals(original.getId()))
                .filter(a -> !excludeAttractionIds.contains(a.getId()))
                .filter(a -> a.getCategory().equalsIgnoreCase(original.getCategory()))
                .findFirst()
                .map(a -> new Alternate(a, explanationService.explainAlternate(original, a, constraintReason)));
    }

    public Optional<Alternate> suggestAlternateRelaxed(Attraction original, TripPreference preference,
                                                       String constraintReason, List<Long> excludeAttractionIds) {
        Optional<Alternate> strict = suggestAlternate(original, preference, constraintReason, excludeAttractionIds);
        if (strict.isPresent()) {
            return strict;
        }
        return this.rank(original.getDestinationId(), preference).stream()
                .map(ScoredAttraction::attraction)
                .filter(a -> !a.getId().equals(original.getId()))
                .filter(a -> !excludeAttractionIds.contains(a.getId()))
                .findFirst()
                .map(a -> new Alternate(a, explanationService.explainAlternate(original, a,
                        constraintReason + " (no same-category option was available)")));
    }

    public record Alternate(Attraction attraction, String explanation) {
    }
}
