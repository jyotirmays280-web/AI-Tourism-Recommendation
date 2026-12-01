package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Data Layer — Tourist Feedback and Insights module.
 * One traveller feedback submission, written by FeedbackService and read
 * back by FeedbackInsightsAggregator for the /api/insights/summary endpoint.
 */
@Entity
@Table(name = "feedback_log")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FeedbackLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_preference_id")
    private Long tripPreferenceId; // nullable — feedback can be general, not tied to a session

    @Column(nullable = false)
    private int rating; // 1-5

    @Column(nullable = false, length = 40)
    private String category; // ACCURACY, RELEVANCE, MISSING_DATA, UX, OTHER

    @Column(length = 1000)
    private String comments;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
