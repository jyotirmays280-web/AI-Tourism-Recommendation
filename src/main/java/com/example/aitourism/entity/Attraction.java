package com.example.aitourism.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

/**
 * Data Layer — the core dataset table.
 * *** FIXED *** carries latitude/longitude and transportHints so the
 * dataset explicitly covers the "location labels" and "transport hints"
 * named in the problem statement's dataset requirement; GeoDistanceUtils
 * (Intelligence Layer) reads lat/long for proximity grouping.
 */
@Entity
@Table(name = "attraction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Attraction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destination_id", nullable = false)
    private Long destinationId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(name = "category", length = 80)
    private String category; // denormalized label; Category table is the canonical list

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "attraction_interest_tags", joinColumns = @JoinColumn(name = "attraction_id"))
    @Column(name = "interest_tag", length = 80)
    @Builder.Default
    private List<String> interestTags = new ArrayList<>();

   // @Lob
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "description")
    private String description;

    @Column(name = "indicative_duration_minutes")
    private Integer indicativeDurationMinutes;

    @Column(name = "accessibility_notes", length = 1000)
    private String accessibilityNotes;

    @Column(name = "seasonal_notes", length = 500)
    private String seasonalNotes;

    // --- *** FIXED: location + transport fields *** ---
    @Column(precision = 10)
    private Double latitude;

    @Column(precision = 10)
    private Double longitude;

    @Column(name = "transport_hints", length = 1000)
    private String transportHints; // e.g. "Nearest metro: X, 10 min walk; auto stand at gate 2"

    @Column(name = "family_friendly")
    private Boolean familyFriendly;

    @Column(name = "source_id")
    private Long sourceId; // FK to SourceRegister

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;
}
