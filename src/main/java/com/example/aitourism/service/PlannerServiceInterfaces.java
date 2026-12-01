package com.example.aitourism.service;
import com.example.aitourism.dto.Request.ChatQueryRequest;
import com.example.aitourism.dto.Request.FeedbackRequest;
import com.example.aitourism.dto.Request.ItineraryGenerateRequest;
import com.example.aitourism.dto.Request.TripPreferenceRequest;
import com.example.aitourism.dto.Response.*;

import java.util.List;

/**
 * Forward-declared service contracts for the controller layer.
 *
 * These interfaces exist ONLY so the controllers below are self-consistent
 * and compilable in isolation. Concrete implementations
 * (RecommendationService, ItineraryGeneratorService, RetrievalService +
 * PromptBuilder + ChatClient, FeedbackService, FeedbackInsightsAggregator,
 * etc., per the Full Backend Architecture doc) belong to the Data / RAG /
 * Intelligence / Responsible AI layers and are delivered separately.
 * Grouped in one file here purely to keep this delivery scoped to
 * config + controller as requested.
 */
public class PlannerServiceInterfaces {

    public interface TripPreferenceService {
        TripContextResponse capture(TripPreferenceRequest request);
        TripContextResponse getById(Long id);
    }

    public interface AttractionService {
        List<RecommendationResponse> list(String destination, String category,
                                          String interest, Boolean accessibleOnly);
    }

    public interface ItineraryService {
        ItineraryResponse generate(ItineraryGenerateRequest request);
    }

    public interface ChatService {
        ChatAnswerResponse ask(ChatQueryRequest request);
    }

    public interface FeedbackService {
        FeedbackAckResponse capture(FeedbackRequest request);
    }

    public interface InsightsService {
        InsightsSummaryResponse summarize();
    }
}
