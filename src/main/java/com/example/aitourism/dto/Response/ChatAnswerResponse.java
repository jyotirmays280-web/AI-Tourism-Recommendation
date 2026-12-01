package com.example.aitourism.dto.Response;

import java.util.List;

public record ChatAnswerResponse(
        String answer,
        List<String> sourceIds,
        boolean isMock,
        boolean lowConfidenceCaveat, // set by ResponsibleAiFilter fallback path
        String audioUrl              // populated only if BulbulService was invoked
) {}
