package com.example.aitourism.dto.Response;


import java.util.List;

public record TripContextResponse(
        Long tripPreferenceId,
        String destination,
        int dayCount,
        List<String> interests,
        String budgetBand,
        String travellerType,
        List<String> mobilityNeeds,
        String languagePreference
) {}
