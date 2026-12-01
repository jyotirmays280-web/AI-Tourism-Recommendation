package com.example.aitourism.mapper;
import com.example.aitourism.dto.Response.ItineraryResponse;
import com.example.aitourism.dto.Response.RecommendationResponse;
import com.example.aitourism.entity.Attraction;
import com.example.aitourism.entity.ItineraryDay;
import com.example.aitourism.entity.ItineraryItem;
import com.example.aitourism.entity.ItineraryPlan;
import com.example.aitourism.repository.AttractionRepository;
import com.example.aitourism.repository.ItineraryDayRepository;
import com.example.aitourism.repository.ItineraryItemRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Application Layer.
 * Reassembles the persisted ItineraryPlan -&gt; ItineraryDay -&gt; ItineraryItem
 * tree (plain FK columns, no JPA cascade — see entity package notes) into
 * the API's nested ItineraryResponse shape. Extracted out of
 * ItineraryServiceImpl so the query-and-reassemble logic has one home and
 * isn't duplicated if another caller (e.g. a future "get itinerary by id"
 * endpoint) needs the same shape.
 */
@Component
public class ItineraryMapper {

    private final ItineraryDayRepository itineraryDayRepository;
    private final ItineraryItemRepository itineraryItemRepository;
    private final AttractionRepository attractionRepository;
    private final AttractionMapper attractionMapper;

    public ItineraryMapper(ItineraryDayRepository itineraryDayRepository,
                           ItineraryItemRepository itineraryItemRepository,
                           AttractionRepository attractionRepository,
                           AttractionMapper attractionMapper) {
        this.itineraryDayRepository = itineraryDayRepository;
        this.itineraryItemRepository = itineraryItemRepository;
        this.attractionRepository = attractionRepository;
        this.attractionMapper = attractionMapper;
    }

    public ItineraryResponse toResponse(ItineraryPlan plan) {
        List<ItineraryDay> days = itineraryDayRepository.findByItineraryPlanIdOrderByDayNumberAsc(plan.getId());

        List<ItineraryResponse.DayPlan> dayPlans = days.stream()
                .map(this::toDayPlan)
                .toList();

        return new ItineraryResponse(plan.getId(), plan.getDestination(), dayPlans, plan.isContainsMockData());
    }

    private ItineraryResponse.DayPlan toDayPlan(ItineraryDay day) {
        List<ItineraryItem> items = itineraryItemRepository.findByItineraryDayIdOrderByOrderIndexAsc(day.getId());

        Map<Long, Attraction> attractionsById = attractionRepository
                .findAllById(items.stream().map(ItineraryItem::getAttractionId).toList())
                .stream()
                .collect(Collectors.toMap(Attraction::getId, a -> a));

        List<RecommendationResponse> recommendations = items.stream()
                .map(item -> attractionMapper.toResponse(
                        attractionsById.get(item.getAttractionId()), item.getReasonForRecommendation()))
                .toList();

        return new ItineraryResponse.DayPlan(day.getDayNumber(), recommendations, day.getEstimatedTotalMinutes());
    }
}
