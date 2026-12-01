package com.example.aitourism.repository;

import com.example.aitourism.entity.ItineraryDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data Layer.
 * Repository for itinerary day rows. The parent itinerary plan is accessed
 * via ItineraryRepository while the child day/items are queried by plan/day id.
 */
public interface ItineraryDayRepository extends JpaRepository<ItineraryDay, Long> {

    List<ItineraryDay> findByItineraryPlanIdOrderByDayNumberAsc(Long itineraryPlanId);
}
