package com.example.aitourism.dto.Request;

public record ChatQueryRequest(
        String question,
        Long destinationId,
        String category
) {}
