package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Layer — reference/lookup entity.
 * A single Indian destination or region in scope for the prototype
 * (e.g. "Jaipur", "Goa"). Attractions, facilities and FAQ entries all key
 * off destinationId.
 */
@Entity
@Table(name = "destination")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(length = 100)
    private String state;

    @Column(length = 2000)
    private String description;

    @Column(name = "seasonal_note", length = 500)
    private String seasonalNote; // e.g. "Best visited Oct-Mar" — indicative only

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;
}