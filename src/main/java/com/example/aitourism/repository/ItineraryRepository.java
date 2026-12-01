package com.example.aitourism.repository;

import com.example.aitourism.entity.ItineraryPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data Layer.
 * Repository for the itinerary aggregate root. Day- and item-level access
 * live in ItineraryDayRepository / ItineraryItemRepository, queried by parent ids.
 */
public interface ItineraryRepository extends JpaRepository<ItineraryPlan, Long> {

    List<ItineraryPlan> findByTripPreferenceIdOrderByCreatedAtDesc(Long tripPreferenceId);
}
