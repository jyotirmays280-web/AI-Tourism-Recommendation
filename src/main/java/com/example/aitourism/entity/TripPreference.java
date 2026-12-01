package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Layer — Trip Preference Capture module output.
 * The structured trip context TripPreferenceController persists and every
 * downstream module (ItineraryGeneratorService, ChatController) reads from.
 */
@Entity
@Table(name = "trip_preference")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TripPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String destination;

    @Column(name = "day_count", nullable = false)
    private int dayCount;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trip_preference_interests", joinColumns = @JoinColumn(name = "trip_preference_id"))
    @Column(name = "interest", length = 80)
    @Builder.Default
    private List<String> interests = new ArrayList<>();

    @Column(name = "budget_band", length = 20)
    private String budgetBand; // LOW / MEDIUM / HIGH — indicative only

    @Column(name = "traveller_type", length = 30)
    private String travellerType; // FAMILY / SOLO / SENIOR / GROUP

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "trip_preference_mobility_needs", joinColumns = @JoinColumn(name = "trip_preference_id"))
    @Column(name = "mobility_need", length = 60)
    @Builder.Default
    private List<String> mobilityNeeds = new ArrayList<>();

    @Column(name = "language_preference", length = 20)
    private String languagePreference; // e.g. en, hi, hinglish

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
