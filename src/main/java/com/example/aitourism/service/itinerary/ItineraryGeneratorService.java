package com.example.aitourism.service.itinerary;

import com.example.aitourism.entity.*;
import com.example.aitourism.repository.*;
import com.example.aitourism.service.recommendation.AlternateSuggestionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Intelligence Layer — core of the Itinerary and Recommendation Engine
 * module. Allocates ranked attractions across the requested day count
 * using duration/proximity (via TimeEstimationService), applying an
 * AlternateSuggestionService substitution when a constraint override is
 * supplied, and persists the Plan -&gt; Day -&gt; Item tree.
 */
@Slf4j
@Service
public class ItineraryGeneratorService {

    private static final int DAY_BUDGET_MINUTES = 480; // ~8 hour touring day
    private static final int MAX_STOPS_PER_DAY = 5;

    private final AlternateSuggestionService alternateSuggestionService;
    private final TimeEstimationService timeEstimationService;
    private final DestinationRepository destinationRepository;
    private final TripPreferenceRepository tripPreferenceRepository;
    private final ItineraryRepository itineraryRepository;
    private final ItineraryDayRepository itineraryDayRepository;
    private final ItineraryItemRepository itineraryItemRepository;

    public ItineraryGeneratorService(
            AlternateSuggestionService alternateSuggestionService,
            TimeEstimationService timeEstimationService,
            DestinationRepository destinationRepository,
            TripPreferenceRepository tripPreferenceRepository,
            ItineraryRepository itineraryRepository,
            ItineraryDayRepository itineraryDayRepository,
            ItineraryItemRepository itineraryItemRepository) {
        this.alternateSuggestionService = alternateSuggestionService;
        this.timeEstimationService = timeEstimationService;
        this.destinationRepository = destinationRepository;
        this.tripPreferenceRepository = tripPreferenceRepository;
        this.itineraryRepository = itineraryRepository;
        this.itineraryDayRepository = itineraryDayRepository;
        this.itineraryItemRepository = itineraryItemRepository;
    }

    /**
     * Generates and persists a full itinerary for the given trip
     * preference. If constraintOverride names a closed/unavailable
     * attraction (format: "closed:&lt;attractionId&gt;"), that attraction is
     * swapped for an alternate before allocation.
     */
    @Transactional
    public ItineraryPlan generate(Long tripPreferenceId, String constraintOverride) {
        TripPreference preference = tripPreferenceRepository.findById(tripPreferenceId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown tripPreferenceId: " + tripPreferenceId));

        Destination destination = destinationRepository.findByNameIgnoreCase(preference.getDestination())
                .orElseThrow(() -> new IllegalStateException("No prepared data for destination: " + preference.getDestination()));

        List<AlternateSuggestionService.ScoredAttraction> ranked =
                alternateSuggestionService.rank(destination.getId(), preference);

        Long excludedAttractionId = parseClosedAttractionId(constraintOverride);

        ItineraryPlan plan = ItineraryPlan.builder()
                .tripPreferenceId(tripPreferenceId)
                .destination(preference.getDestination())
                .containsMockData(ranked.stream().anyMatch(sa -> sa.attraction().isMock()))
                .build();
        plan = itineraryRepository.save(plan);

        List<Long> usedAttractionIds = new ArrayList<>();
        int rankedCursor = 0;

        for (int dayNumber = 1; dayNumber <= preference.getDayCount(); dayNumber++) {
            List<Attraction> dayAttractions = new ArrayList<>();
            List<AlternateSuggestionService.ScoredAttraction> dayScored = new ArrayList<>();

            while (dayAttractions.size() < MAX_STOPS_PER_DAY && rankedCursor < ranked.size()) {
                AlternateSuggestionService.ScoredAttraction candidate = ranked.get(rankedCursor++);
                Attraction attraction = candidate.attraction();

                if (usedAttractionIds.contains(attraction.getId())) {
                    continue;
                }
                if (attraction.getId().equals(excludedAttractionId)) {
                    var alternate = alternateSuggestionService.suggestAlternateRelaxed(
                            attraction, preference, "it is marked unavailable for your dates", usedAttractionIds);
                    if (alternate.isEmpty()) {
                        continue;
                    }
                    attraction = alternate.get().attraction();
                }

                if (!timeEstimationService.fitsWithinDayBudget(dayAttractions, attraction, DAY_BUDGET_MINUTES)) {
                    continue;
                }

                dayAttractions.add(attraction);
                dayScored.add(candidate);
                usedAttractionIds.add(attraction.getId());
            }

            ItineraryDay day = ItineraryDay.builder()
                    .itineraryPlan(plan)
                    .dayNumber(dayNumber)
                    .estimatedTotalMinutes(timeEstimationService.estimateDayTotalMinutes(dayAttractions))
                    .build();
            day = itineraryDayRepository.save(day);

            for (int i = 0; i < dayAttractions.size(); i++) {
                Attraction attraction = dayAttractions.get(i);
                AlternateSuggestionService.ScoredAttraction scored = dayScored.get(i);
                ItineraryItem item = ItineraryItem.builder()
                        .itineraryDay(day)
                        .attractionId(attraction.getId())
                        .orderIndex(i)
                        .reasonForRecommendation(scored.reason())
                        .sourceIds(scored.sourceIds())
                        .isMock(attraction.isMock())
                        .build();
                itineraryItemRepository.save(item);
            }
        }

        log.info("ItineraryGeneratorService: generated {}-day itinerary (planId={}) for tripPreferenceId={}",
                preference.getDayCount(), plan.getId(), tripPreferenceId);

        return plan;
    }

    private Long parseClosedAttractionId(String constraintOverride) {
        if (constraintOverride == null || !constraintOverride.startsWith("closed:")) {
            return null;
        }
        try {
            return Long.parseLong(constraintOverride.substring("closed:".length()).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
