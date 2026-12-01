package com.example.aitourism.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Layer — Itinerary and Recommendation Engine module output.
 * Root of the generated itinerary (Plan -> Day -> Item), produced by
 * ItineraryGeneratorService for a given TripPreference.
 *
 * Deliberately uses plain FK id columns (tripPreferenceId here; planId /
 * dayId on the children below) rather than JPA object-graph relations, to
 * stay consistent with the rest of the entity package (destinationId,
 * sourceId, attractionId are all plain Longs). ItineraryRepository /
 * ItineraryGeneratorService assemble the Plan -> Day -> Item tree by
 * querying children off the parent id.
 */
@Entity
@Table(name = "itinerary_plan")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraryPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trip_preference_id", nullable = false)
    private Long tripPreferenceId;

    @Column(nullable = false, length = 150)
    private String destination;

    @Column(name = "contains_mock_data", nullable = false)
    @Builder.Default
    private boolean containsMockData = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "itineraryPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<ItineraryDay> days = new ArrayList<>();

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
