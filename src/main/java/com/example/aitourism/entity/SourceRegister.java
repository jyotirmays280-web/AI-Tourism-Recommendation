package com.example.aitourism.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Data Layer — Responsible AI support.
 * The source/mock register named in the problem statement's data pipeline
 * requirement ("a simple source register"). Every Attraction, FaqEntry and
 * DocumentChunk that isn't purely mock should be traceable back to a row
 * here via SourceCitationBuilder.
 */
@Entity
@Table(name = "source_register")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SourceRegister {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_name", nullable = false, length = 200)
    private String sourceName; // e.g. "State Tourism Board Website", "Team-curated mock data"

    @Column(name = "source_type", length = 60)
    private String sourceType; // e.g. OFFICIAL_SITE, BLOG, MOCK, MANUAL_CURATION

    @Column(length = 500)
    private String url; // nullable for mock/manual entries

    @Column(name = "retrieved_date")
    private LocalDate retrievedDate;

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;

    @Column(length = 500)
    private String notes;
}
