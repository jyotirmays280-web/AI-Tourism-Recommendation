package com.example.aitourism.dto.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record TripPreferenceRequest(
        @NotBlank
        String destination,
        @Min(1)
        int dayCount,
        List<String> interests,
        String budgetBand,
        String travellerType,
        List<String> mobilityNeeds,
        String languagePreference
) {}
