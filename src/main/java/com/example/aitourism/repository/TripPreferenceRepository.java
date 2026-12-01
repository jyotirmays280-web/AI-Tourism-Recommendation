package com.example.aitourism.repository;
import com.example.aitourism.entity.TripPreference;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TripPreferenceRepository extends JpaRepository<TripPreference, Long> {

    List<TripPreference> findByDestinationIgnoreCaseOrderByCreatedAtDesc(String destination);
}
