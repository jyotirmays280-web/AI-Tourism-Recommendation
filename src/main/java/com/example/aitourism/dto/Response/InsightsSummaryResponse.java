package com.example.aitourism.dto.Response;

import java.util.List;
import java.util.Map;

public record InsightsSummaryResponse(
        long totalFeedbackCount,
        double averageRating,
        Map<String, Long> feedbackCountByCategory,
        List<String> topReportedIssues,
        double retrievalHitRate,        // from RAG evaluation logging
        double mockDataDisclosureRate   // Responsible AI metric
) {}
