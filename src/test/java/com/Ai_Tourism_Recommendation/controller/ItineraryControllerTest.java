package com.Ai_Tourism_Recommendation.controller;

import com.example.aitourism.controller.ItineraryController;
import com.example.aitourism.dto.Request.ItineraryGenerateRequest;
import com.example.aitourism.dto.Response.ItineraryResponse;
import com.example.aitourism.entity.ItineraryPlan;
import com.example.aitourism.mapper.ItineraryMapper;
import com.example.aitourism.service.itinerary.ItineraryGeneratorService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ItineraryControllerTest {

    @Test
    void shouldGenerateItineraryAndReturnCreatedResponse() {
        ItineraryGeneratorService itineraryService = mock(ItineraryGeneratorService.class);
        ItineraryMapper itineraryMapper = mock(ItineraryMapper.class);
        ItineraryController controller = new ItineraryController(itineraryService, itineraryMapper);
        ItineraryGenerateRequest request = new ItineraryGenerateRequest(42L, "closed:7");
        ItineraryPlan plan = ItineraryPlan.builder().id(10L).build();
        ItineraryResponse response = new ItineraryResponse(10L, "Jaipur", java.util.List.of(), false);
        when(itineraryService.generate(42L, "closed:7")).thenReturn(plan);
        when(itineraryMapper.toResponse(plan)).thenReturn(response);

        var result = controller.generate(request);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(response, result.getBody());
        verify(itineraryService).generate(42L, "closed:7");
        verify(itineraryMapper).toResponse(plan);
    }
}
