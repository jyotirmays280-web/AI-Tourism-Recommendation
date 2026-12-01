package com.example.aitourism.mapper;
import com.example.aitourism.dto.Response.RecommendationResponse;
import com.example.aitourism.entity.Attraction;
import com.example.aitourism.utils.SourceCitationBuilder;
import org.springframework.stereotype.Component;

/**
 * Application Layer.
 * Converts Attraction entities into the API's RecommendationResponse DTO.
 * Centralized here so AttractionServiceImpl and ItineraryServiceImpl build
 * the same response shape the same way instead of each hand-rolling it.
 * reasonForRecommendation is optional — plain attraction browsing (no trip
 * context) passes null; itinerary generation passes the
 * ExplanationService/RecommendationService reason.
 */
@Component
public class AttractionMapper {

    private final SourceCitationBuilder sourceCitationBuilder;

    public AttractionMapper(SourceCitationBuilder sourceCitationBuilder) {
        this.sourceCitationBuilder = sourceCitationBuilder;
    }

    public RecommendationResponse toResponse(Attraction attraction, String reasonForRecommendation) {
        return new RecommendationResponse(
                attraction.getId(),
                attraction.getName(),
                attraction.getCategory(),
                attraction.getIndicativeDurationMinutes() != null ? attraction.getIndicativeDurationMinutes() : 0,
                attraction.getAccessibilityNotes(),
                reasonForRecommendation,
                sourceCitationBuilder.citeAttraction(attraction),
                attraction.isMock()
        );
    }

    /** Convenience overload for the plain-browse path (no trip context, no reason). */
    public RecommendationResponse toResponse(Attraction attraction) {
        return toResponse(attraction, null);
    }
}
