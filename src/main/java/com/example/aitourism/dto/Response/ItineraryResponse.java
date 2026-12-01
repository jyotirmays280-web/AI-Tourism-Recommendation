package com.example.aitourism.dto.Response;

import java.util.List;

public record ItineraryResponse(
        Long itineraryPlanId,
        String destination,
        List<DayPlan> days,
        boolean containsMockData
) {
    public record DayPlan(
            int dayNumber,
            List<RecommendationResponse> items,
            int estimatedTotalMinutes
    ) {}
}
