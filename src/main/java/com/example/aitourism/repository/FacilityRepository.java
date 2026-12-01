package com.example.aitourism.repository;

import com.example.aitourism.entity.Facility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FacilityRepository extends JpaRepository<Facility, Long> {

    List<Facility> findByDestinationId(Long destinationId);

    List<Facility> findByAttractionId(Long attractionId);

    List<Facility> findByDestinationIdAndFacilityTypeIgnoreCase(Long destinationId, String facilityType);
}
