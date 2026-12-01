package com.example.aitourism.repository;

import com.example.aitourism.entity.FeedbackLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data Layer.
 * Repository for traveler feedback logs used by the insights modules.
 */
public interface FeedbackRepository extends JpaRepository<FeedbackLog, Long> {

    List<FeedbackLog> findByTripPreferenceId(Long tripPreferenceId);

    // Returns the average rating across all feedback rows (nullable when no rows exist)
    @org.springframework.data.jpa.repository.Query("SELECT AVG(f.rating) FROM FeedbackLog f")
    Double findAverageRating();
}
