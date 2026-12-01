package com.example.aitourism.controller;

import com.example.aitourism.dto.Response.RecommendationResponse;
import com.example.aitourism.entity.Attraction;
import com.example.aitourism.repository.AttractionRepository;
import com.example.aitourism.repository.DestinationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Application Layer — Tourism Knowledge Base module (read path).
 * Straight filtered listing over the prepared Attraction dataset — no LLM
 * call involved, used by the front end for browsing outside the itinerary
 * flow (e.g. "show me all accessible attractions in Jaipur").
 */
@RestController
@RequestMapping("/api/attractions")
@Tag(name = "Attractions", description = "Browse and filter the prepared tourism dataset")
public class AttractionController {

    private final AttractionRepository attractionRepository;
    private final DestinationRepository destinationRepository;

    public AttractionController(AttractionRepository attractionRepository, DestinationRepository destinationRepository) {
        this.attractionRepository = attractionRepository;
        this.destinationRepository = destinationRepository;
    }

    @Operation(summary = "List/filter attractions by destination, category, interest tag and accessibility")
    @GetMapping
    public ResponseEntity<List<RecommendationResponse>> list(
            @RequestParam String destination,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String interest,
            @RequestParam(required = false) Boolean accessibleOnly) {

        var destOpt = destinationRepository.findByNameIgnoreCase(destination);
        if (destOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Long destId = destOpt.get().getId();
        boolean accessible = Boolean.TRUE.equals(accessibleOnly);

        List<Attraction> attractions = attractionRepository.findByDestinationId(destId).stream()
                .filter(a -> category == null || category.isBlank()
                        || (a.getCategory() != null && a.getCategory().equalsIgnoreCase(category)))
                .filter(a -> interest == null || interest.isBlank()
                        || (a.getInterestTags() != null && a.getInterestTags().stream()
                        .anyMatch(tag -> tag.equalsIgnoreCase(interest))))
                .filter(a -> !accessible
                        || (a.getAccessibilityNotes() != null
                        && !a.getAccessibilityNotes().equalsIgnoreCase("Not documented")))
                .toList();

        List<RecommendationResponse> resp = attractions.stream()
                .map(a -> new RecommendationResponse(
                        a.getId(),
                        a.getName(),
                        a.getCategory(),
                        a.getIndicativeDurationMinutes() == null ? 0 : a.getIndicativeDurationMinutes(),
                        a.getAccessibilityNotes(),
                        null,
                        List.of(),
                        a.isMock()))
                .toList();

        return ResponseEntity.ok(resp);
    }
}
