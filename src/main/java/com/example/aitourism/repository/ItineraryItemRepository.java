package com.example.aitourism.repository;
import com.example.aitourism.entity.ItineraryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data Layer — companion to ItineraryRepository for the Item level of the
 * itinerary aggregate. Public (not folded into ItineraryRepository.java)
 * so ItineraryGeneratorService and ItineraryMapper, which live in other
 * packages, can query it directly.
 */
public interface ItineraryItemRepository extends JpaRepository<ItineraryItem, Long> {

    List<ItineraryItem> findByItineraryDayIdOrderByOrderIndexAsc(Long itineraryDayId);
}
