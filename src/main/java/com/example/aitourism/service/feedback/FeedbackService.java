package com.example.aitourism.service.feedback;
import com.example.aitourism.entity.FeedbackLog;
import com.example.aitourism.repository.FeedbackRepository;
import org.springframework.stereotype.Service;

/**
 * Responsible AI Layer — Tourist Feedback and Insights module.
 * Writes traveller feedback to FeedbackLog. Kept deliberately separate
 * from com.tourism.planner.service.PlannerServiceInterfaces.FeedbackService
 * (the controller-facing contract) — this class is the concrete
 * persistence step that contract's implementation delegates to.
 */
@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    public FeedbackLog record(Long tripPreferenceId, int rating, String category, String comments) {
        FeedbackLog log = FeedbackLog.builder()
                .tripPreferenceId(tripPreferenceId)
                .rating(rating)
                .category(category)
                .comments(comments)
                .build();
        return feedbackRepository.save(log);
    }
}
