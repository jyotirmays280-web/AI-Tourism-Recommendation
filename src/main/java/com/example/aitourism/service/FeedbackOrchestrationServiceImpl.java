package com.example.aitourism.service;
import com.example.aitourism.dto.Request.FeedbackRequest;
import com.example.aitourism.dto.Response.FeedbackAckResponse;
import com.example.aitourism.entity.FeedbackLog;
import com.example.aitourism.service.feedback.FeedbackService;
import org.springframework.stereotype.Service;

@Service
public class FeedbackOrchestrationServiceImpl {

    private final FeedbackService feedbackService;

    public FeedbackOrchestrationServiceImpl(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    public FeedbackAckResponse capture(FeedbackRequest request) {
        FeedbackLog saved = feedbackService.record(
                request.tripPreferenceId(), request.rating(), request.category(), request.comments());
        return new FeedbackAckResponse(saved.getId(), true, "Thanks — your feedback was recorded.");
    }
}
