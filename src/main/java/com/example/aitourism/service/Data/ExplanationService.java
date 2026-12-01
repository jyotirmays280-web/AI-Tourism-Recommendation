package com.example.aitourism.service.data;
import com.example.aitourism.entity.Attraction;
import com.example.aitourism.entity.TripPreference;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Intelligence Layer (grouped under service/data per the architecture doc).
 * Builds a short, deterministic "why recommended" sentence for a scored
 * attraction — used by RecommendationService/ItineraryGeneratorService so
 * every suggestion is explainable rather than a bare ranked list, per the
 * problem statement's explainability requirement.
 */
@Service
public class ExplanationService {

    public String explain(Attraction attraction, TripPreference preference, double matchScore) {
        List<String> reasons = new ArrayList<>();

        List<String> matchedInterests = attraction.getInterestTags().stream()
                .filter(tag -> preference.getInterests().stream()
                        .anyMatch(i -> i.equalsIgnoreCase(tag)))
                .toList();
        if (!matchedInterests.isEmpty()) {
            reasons.add("matches your interest in " + String.join(", ", matchedInterests));
        }

        if (preference.getMobilityNeeds() != null && !preference.getMobilityNeeds().isEmpty()
                && attraction.getAccessibilityNotes() != null
                && !attraction.getAccessibilityNotes().equalsIgnoreCase("Not documented")) {
            reasons.add("has documented accessibility notes for your mobility needs");
        }

        if ("FAMILY".equalsIgnoreCase(preference.getTravellerType()) && Boolean.TRUE.equals(attraction.getFamilyFriendly())) {
            reasons.add("is tagged family-friendly");
        }

        if (attraction.getIndicativeDurationMinutes() != null && attraction.getIndicativeDurationMinutes() <= 90) {
            reasons.add("fits easily into a day plan at roughly "
                    + attraction.getIndicativeDurationMinutes() + " minutes");
        }

        if (reasons.isEmpty()) {
            reasons.add("is a well-rated " + attraction.getCategory().toLowerCase(Locale.ROOT)
                    + " attraction in " + preference.getDestination());
        }

        String base = attraction.getName() + " " + String.join("; ", reasons) + ".";
        if (attraction.isMock()) {
            base += " (Indicative/mock data — not a real-time or official listing.)";
        }
        return base;
    }

    /**
     * Shorter variant used when an alternate is substituted for a
     * constrained original — names what changed, not just why it's good.
     */
    public String explainAlternate(Attraction original, Attraction alternate, String constraintReason) {
        return "Suggested instead of " + original.getName() + " because " + constraintReason
                + " — " + alternate.getName() + " offers a similar experience in the same category.";
    }
}
