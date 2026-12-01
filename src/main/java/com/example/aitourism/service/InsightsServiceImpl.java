package com.example.aitourism.service;

import com.example.aitourism.dto.Response.InsightsSummaryResponse;
import com.example.aitourism.service.feedback.FeedbackInsightsAggregator;
import org.springframework.stereotype.Service;

/**
 * Application Layer.
 * Implements PlannerServiceInterfaces.InsightsService for
 * InsightsDashboardController — thin wrapper over FeedbackInsightsAggregator.
 */
@Service
public class InsightsServiceImpl implements PlannerServiceInterfaces.InsightsService {

    private final FeedbackInsightsAggregator feedbackInsightsAggregator;

    public InsightsServiceImpl(FeedbackInsightsAggregator feedbackInsightsAggregator) {
        this.feedbackInsightsAggregator = feedbackInsightsAggregator;
    }

    @Override
    public InsightsSummaryResponse summarize() {
        FeedbackInsightsAggregator.InsightsSummary s = feedbackInsightsAggregator.summarize();
        return new InsightsSummaryResponse(
                s.totalFeedbackCount(), s.averageRating(), s.feedbackCountByCategory(),
                s.topReportedIssues(), s.retrievalHitRate(), s.mockDataDisclosureRate());
    }
}
