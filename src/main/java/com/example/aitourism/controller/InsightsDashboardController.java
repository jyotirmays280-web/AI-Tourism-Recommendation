package com.example.aitourism.controller;
import com.example.aitourism.dto.Response.InsightsSummaryResponse;
import com.example.aitourism.service.feedback.FeedbackInsightsAggregator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Application / Responsible AI Layer — Tourist Feedback and Insights module
 * (read path). *** NEW *** — added so the module's expected output
 * ("Feedback log, issue list or simple dashboard") is an actual exposed
 * endpoint the front end/mentors can hit, not just a database table.
 * Delegates to FeedbackInsightsAggregator, which also folds in retrieval
 * hit-rate and mock-data disclosure metrics logged by ResponsibleAiFilter.
 */
@RestController
@RequestMapping("/api/insights")
@Tag(name = "Insights", description = "Aggregated feedback and evaluation metrics dashboard")
public class InsightsDashboardController {


    private final FeedbackInsightsAggregator insightsAggregator;

    public InsightsDashboardController(FeedbackInsightsAggregator insightsAggregator) {
        this.insightsAggregator = insightsAggregator;
    }

    @Operation(summary = "Aggregated feedback counts, top issues and Responsible AI evaluation metrics")
    @GetMapping("/summary")
    public ResponseEntity<InsightsSummaryResponse> summary() {
        FeedbackInsightsAggregator.InsightsSummary s = insightsAggregator.summarize();
        InsightsSummaryResponse resp = new InsightsSummaryResponse(s.totalFeedbackCount(), s.averageRating(), s.feedbackCountByCategory(), s.topReportedIssues(), s.retrievalHitRate(), s.mockDataDisclosureRate());
        return ResponseEntity.ok(resp);
    }
}

