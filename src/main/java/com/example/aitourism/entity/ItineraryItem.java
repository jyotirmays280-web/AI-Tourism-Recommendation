package com.example.aitourism.entity;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonBackReference;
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
 * Data Layer — child of ItineraryDay.
 * A single recommended attraction stop with its position in the day,
 * ExplanationService's reason text, and SourceCitationBuilder's tags.
 */
@Entity
@Table(name = "itinerary_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ItineraryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "itinerary_day_id", nullable = false)
    @JsonBackReference
    private ItineraryDay itineraryDay;

    @Column(name = "attraction_id", nullable = false)
    private Long attractionId;

    @Column(name = "order_index", nullable = false)
    private int orderIndex;

    @Column(name = "reason_for_recommendation", length = 500)
    private String reasonForRecommendation;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "itinerary_item_source_ids", joinColumns = @JoinColumn(name = "itinerary_item_id"))
    @Column(name = "source_id", length = 60)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Builder.Default
    private List<String> sourceIds = new ArrayList<>();

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;
}
