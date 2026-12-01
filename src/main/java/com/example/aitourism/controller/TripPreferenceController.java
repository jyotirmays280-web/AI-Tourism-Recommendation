package com.example.aitourism.controller;

import com.example.aitourism.dto.Request.TripPreferenceRequest;
import com.example.aitourism.dto.Response.TripContextResponse;
import com.example.aitourism.entity.TripPreference;
import com.example.aitourism.repository.TripPreferenceRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Application Layer — Trip Preference Capture module.
 * Captures destination, day count, interests, budget, mobility and language
 * preference, and turns it into a structured trip context used by every
 * downstream module (Itinerary/Recommendation Engine, Chat).
 */
@RestController
@RequestMapping("/api/trip-preferences")
@Tag(name = "Trip Preferences", description = "Capture traveller context for itinerary generation")
public class TripPreferenceController {

    private final TripPreferenceRepository tripPreferenceRepository;

    public TripPreferenceController(TripPreferenceRepository tripPreferenceRepository) {
        this.tripPreferenceRepository = tripPreferenceRepository;
    }

    @Operation(summary = "Capture a traveller's trip preferences and return a structured trip context")
    @PostMapping
    public ResponseEntity<TripContextResponse> capture(@Valid @RequestBody TripPreferenceRequest request) {
        TripPreference preference = TripPreference.builder()
                .destination(request.destination().trim())
                .dayCount(request.dayCount())
                .interests(request.interests() == null ? List.of() : request.interests())
                .budgetBand(request.budgetBand())
                .travellerType(request.travellerType())
                .mobilityNeeds(request.mobilityNeeds() == null ? List.of() : request.mobilityNeeds())
                .languagePreference(request.languagePreference())
                .build();

        TripPreference savedPreference = tripPreferenceRepository.save(preference);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(savedPreference));
    }

    @Operation(summary = "Fetch a previously captured trip context by id")
    @GetMapping("/{id}")
    public ResponseEntity<TripContextResponse> getById(@PathVariable Long id) {
        TripPreference preference = tripPreferenceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Unknown tripPreferenceId: " + id));
        return ResponseEntity.ok(toResponse(preference));
    }

    private TripContextResponse toResponse(TripPreference preference) {
        return new TripContextResponse(
                preference.getId(),
                preference.getDestination(),
                preference.getDayCount(),
                preference.getInterests(),
                preference.getBudgetBand(),
                preference.getTravellerType(),
                preference.getMobilityNeeds(),
                preference.getLanguagePreference()
        );
    }
}