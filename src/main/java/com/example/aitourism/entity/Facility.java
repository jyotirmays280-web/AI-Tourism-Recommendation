package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Layer.
 * A nearby facility for an attraction or destination — restroom, parking,
 * food court, first-aid point, ATM, etc. Supports the "nearby facilities"
 * requirement from the problem statement's dataset section.
 */
@Entity
@Table(name = "facility")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Facility {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destination_id", nullable = false)
    private Long destinationId;

    @Column(name = "attraction_id")
    private Long attractionId; // nullable — some facilities are destination-wide, not attraction-specific

    @Column(nullable = false, length = 150)
    private String name;

    @Column(name = "facility_type", length = 60)
    private String facilityType; // e.g. PARKING, RESTROOM, FOOD, MEDICAL, ATM

    @Column(length = 500)
    private String notes;

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;
}
