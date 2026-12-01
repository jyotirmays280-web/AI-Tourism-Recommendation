package com.example.aitourism.dto.Request;

public record FeedbackRequest(
        Long tripPreferenceId,
        int rating,
        String category,
        String comments
) {}
