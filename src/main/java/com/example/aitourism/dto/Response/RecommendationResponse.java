package com.example.aitourism.dto.Response;

import java.util.List;

public record RecommendationResponse(
        Long attractionId,
        String name,
        String category,
        int indicativeDurationMinutes,
        String accessibilityNotes,
        String reasonForRecommendation, // ExplanationService output
        List<String> sourceIds,          // SourceCitationBuilder output
        boolean isMock
) {}
