package com.example.aitourism.dto.Response;

public record FeedbackAckResponse(
        Long feedbackId,
        boolean recorded,
        String message
) {}
