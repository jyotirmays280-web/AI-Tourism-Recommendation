package com.example.aitourism.controller;

import com.example.aitourism.dto.Request.FeedbackRequest;
import com.example.aitourism.dto.Response.FeedbackAckResponse;
import com.example.aitourism.service.feedback.FeedbackService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Application Layer — Tourist Feedback and Insights module (write path).
 * Persists feedback via FeedbackService (Responsible AI Layer), closing the
 * loop referenced in Section 13/14 of the problem statement. Read-side
 * aggregation is exposed separately by InsightsDashboardController.
 */
@RestController
@RequestMapping("/api/feedback")
@Tag(name = "Feedback", description = "Capture traveller feedback for the Responsible AI feedback loop")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @Operation(summary = "Capture traveller feedback on a recommendation or itinerary")
    @PostMapping
    public ResponseEntity<FeedbackAckResponse> capture(@Valid @RequestBody FeedbackRequest request) {
        // TODO: map request -> FeedbackService.record(...) when DTO fields are available
        FeedbackAckResponse response = new FeedbackAckResponse(null, false, "Not implemented");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}