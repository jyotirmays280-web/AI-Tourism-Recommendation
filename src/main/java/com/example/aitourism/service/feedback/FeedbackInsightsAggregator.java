package com.example.aitourism.service.feedback;
import com.example.aitourism.entity.FeedbackLog;
import com.example.aitourism.repository.FeedbackRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Responsible AI Layer — *** NEW *** aggregation backing
 * GET /api/insights/summary. Turns the raw FeedbackLog table into counts
 * by category, an average rating, and a "top reported issues" list (lowest
 * rated categories) — plus placeholders for the retrieval hit-rate and
 * mock-data disclosure rate, which are populated from SLF4J/Logback
 * evaluation logs in the full Responsible AI metrics pipeline (not
 * available from this table alone, so 0.0 here is an explicit "not yet
 * wired" default rather than a fabricated number).
 */
@Service
public class FeedbackInsightsAggregator {

    private final FeedbackRepository feedbackRepository;

    public FeedbackInsightsAggregator(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    public record InsightsSummary(
            long totalFeedbackCount,
            double averageRating,
            Map<String, Long> feedbackCountByCategory,
            List<String> topReportedIssues,
            double retrievalHitRate,
            double mockDataDisclosureRate
    ) {
    }

    public InsightsSummary summarize() {
        List<FeedbackLog> all = feedbackRepository.findAll();

        Map<String, Long> byCategory = all.stream()
                .collect(Collectors.groupingBy(FeedbackLog::getCategory, Collectors.counting()));

        Map<String, Double> avgRatingByCategory = all.stream()
                .collect(Collectors.groupingBy(FeedbackLog::getCategory,
                        Collectors.averagingInt(FeedbackLog::getRating)));

        List<String> topIssues = avgRatingByCategory.entrySet().stream()
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .limit(3)
                .map(e -> e.getKey() + " (avg rating " + String.format("%.1f", e.getValue()) + ")")
                .toList();

        Double avgRating = feedbackRepository.findAverageRating();

        return new InsightsSummary(
                all.size(),
                avgRating != null ? avgRating : 0.0,
                byCategory,
                topIssues,
                0.0, // TODO: wire from retrieval evaluation logs (RetrievalServiceTest / eval notebook)
                0.0  // TODO: wire from ResponsibleAiFilter mock-tagging logs
        );
    }
}
