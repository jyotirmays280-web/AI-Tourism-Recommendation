package com.example.aitourism.entity;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Layer — child of ItineraryPlan.
 * One day of a generated itinerary; estimatedTotalMinutes is the sum of its
 * ItineraryItem durations plus buffer/transit time from TimeEstimationService.
 */
@Entity
@Table(name = "itinerary_day")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraryDay {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "itinerary_plan_id", nullable = false)
    @JsonBackReference
    private ItineraryPlan itineraryPlan;

    @Column(name = "day_number", nullable = false)
    private int dayNumber;

    @Column(name = "estimated_total_minutes")
    private Integer estimatedTotalMinutes;

    @OneToMany(mappedBy = "itineraryDay", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<ItineraryItem> items = new ArrayList<>();
}
