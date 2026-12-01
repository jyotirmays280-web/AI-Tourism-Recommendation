package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/**
 * Data Layer.
 * Public tourism FAQ text for a destination — raw source material that
 * ChunkingService splits into DocumentChunk rows for retrieval.
 */
@Entity
@Table(name = "faq_entry")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaqEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destination_id", nullable = false)
    private Long destinationId;

    @Column(nullable = false, length = 500)
    private String question;

    @Lob
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "answer_text", nullable = false)
    private String answerText;

    @Column(name = "source_id")
    private Long sourceId; // FK to SourceRegister

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;
}
