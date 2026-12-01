package com.example.aitourism.dto.Request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItineraryGenerateRequest(
        @NotNull @Positive
        Long tripPreferenceId,
        String constraintOverride
) {}
