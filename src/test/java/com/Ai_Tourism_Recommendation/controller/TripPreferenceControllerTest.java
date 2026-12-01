package com.Ai_Tourism_Recommendation.controller;

import com.example.aitourism.controller.TripPreferenceController;
import com.example.aitourism.dto.Request.TripPreferenceRequest;
import com.example.aitourism.entity.TripPreference;
import com.example.aitourism.repository.TripPreferenceRepository;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TripPreferenceControllerTest {

    @Test
    void capturePersistsPreferencesAndReturnsGeneratedId() {
        TripPreferenceRepository repository = mock(TripPreferenceRepository.class);
        when(repository.save(any(TripPreference.class))).thenAnswer(invocation -> {
            TripPreference preference = invocation.getArgument(0);
            preference.setId(17L);
            return preference;
        });
        TripPreferenceController controller = new TripPreferenceController(repository);

        var response = controller.capture(new TripPreferenceRequest(
                " Jaipur ", 3, List.of("history"), "MEDIUM", "SOLO", null, "en"));

        assertEquals(201, response.getStatusCode().value());
        assertEquals(17L, response.getBody().tripPreferenceId());
        assertEquals("Jaipur", response.getBody().destination());
        assertEquals(List.of("history"), response.getBody().interests());
        assertEquals(List.of(), response.getBody().mobilityNeeds());
        verify(repository).save(any(TripPreference.class));
    }

    @Test
    void getByIdReturnsPersistedPreferences() {
        TripPreferenceRepository repository = mock(TripPreferenceRepository.class);
        TripPreference preference = TripPreference.builder()
                .id(17L)
                .destination("Jaipur")
                .dayCount(3)
                .interests(List.of("history"))
                .mobilityNeeds(List.of())
                .build();
        when(repository.findById(17L)).thenReturn(Optional.of(preference));
        TripPreferenceController controller = new TripPreferenceController(repository);

        var response = controller.getById(17L);

        assertEquals(17L, response.getBody().tripPreferenceId());
        assertEquals("Jaipur", response.getBody().destination());
        assertEquals(3, response.getBody().dayCount());
    }
}
