package com.example.aitourism.controller;

import com.example.aitourism.dto.Request.ItineraryGenerateRequest;
import com.example.aitourism.dto.Response.ItineraryResponse;
import com.example.aitourism.entity.ItineraryPlan;
import com.example.aitourism.mapper.ItineraryMapper;
import com.example.aitourism.service.itinerary.ItineraryGeneratorService;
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
 * Application Layer — Itinerary and Recommendation Engine module.
 * Delegates to ItineraryGeneratorService (ranking + time estimation +
 * proximity grouping via GeoDistanceUtils) and AlternateSuggestionService
 * when a constraint override is supplied. Every returned item is expected
 * to carry an ExplanationService reason and SourceCitationBuilder tags.
 */
@RestController
@RequestMapping("/api/itinerary")
@Tag(name = "Itinerary", description = "Generate day-wise, personalized itineraries")
public class ItineraryController {

    private final ItineraryGeneratorService itineraryService;
    private final ItineraryMapper itineraryMapper;

    public ItineraryController(ItineraryGeneratorService itineraryService, ItineraryMapper itineraryMapper) {
        this.itineraryService = itineraryService;
        this.itineraryMapper = itineraryMapper;
    }

    @Operation(summary = "Generate a day-wise itinerary with ranked recommendations, "
            + "time estimates and alternates for a captured trip preference")
    @PostMapping("/generate")
    public ResponseEntity<ItineraryResponse> generate(@Valid @RequestBody ItineraryGenerateRequest request) {
        ItineraryPlan plan = itineraryService.generate(request.tripPreferenceId(), request.constraintOverride());
        return ResponseEntity.status(HttpStatus.CREATED).body(itineraryMapper.toResponse(plan));
    }
}
