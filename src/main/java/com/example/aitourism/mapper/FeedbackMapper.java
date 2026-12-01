package com.example.aitourism.mapper;
import com.example.aitourism.dto.Request.FeedbackRequest;
import com.example.aitourism.dto.Response.FeedbackAckResponse;
import com.example.aitourism.entity.FeedbackLog;
import org.springframework.stereotype.Component;

/**
 * Application Layer.
 * Converts between FeedbackRequest/FeedbackLog/FeedbackAckResponse.
 * Kept intentionally thin — FeedbackLog's createdAt is set by @PrePersist,
 * not here.
 */
@Component
public class FeedbackMapper {

    public FeedbackLog toEntity(FeedbackRequest request) {
        return FeedbackLog.builder()
                .tripPreferenceId(request.tripPreferenceId())
                .rating(request.rating())
                .category(request.category())
                .comments(request.comments())
                .build();
    }

    public FeedbackAckResponse toAckResponse(FeedbackLog saved) {
        return new FeedbackAckResponse(saved.getId(), true, "Thanks — your feedback was recorded.");
    }
}
