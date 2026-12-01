package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data Layer — reference/lookup entity.
 * Attraction category, e.g. HERITAGE, NATURE, ADVENTURE, FOOD, MUSEUM.
 * Kept as a managed table (rather than a free-text field) so the front end
 * can drive category filters off a stable list.
 */
@Entity
@Table(name = "category")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    @Column(length = 500)
    private String description;
}
