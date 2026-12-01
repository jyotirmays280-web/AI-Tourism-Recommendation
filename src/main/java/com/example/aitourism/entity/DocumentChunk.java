package com.example.aitourism.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

/**
 * RAG Layer — *** NEW *** entity backing VectorChunkRepository.
 *
 * NOTE (MySQL switch): the original design paired this table with PGVector,
 * storing the embedding vector directly in a Postgres column for in-SQL
 * cosine-distance queries. With the primary datastore now MySQL — which has
 * no native vector column type — the embedding itself lives in the external
 * Chroma vector store (see VectorStoreConfig/Spring AI VectorStore), and
 * this row only keeps the chunk's text + metadata plus vectorStoreId, the
 * id Chroma uses to look up the matching embedding. RetrievalService calls
 * the VectorStore for similarity search, then joins back to this table (or
 * this table's fields ride along in the VectorStore document metadata) for
 * destination/category/source filtering and citation.
 */
@Entity
@Table(name = "document_chunk")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentChunk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "destination_id", nullable = false)
    private Long destinationId;

    @Column(length = 80)
    private String category; // e.g. ATTRACTION, FAQ, GENERAL — chunk's source content type

    @Column(name = "source_id")
    private Long sourceId; // FK to SourceRegister

   // @Lob
   @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "chunk_text", nullable = false)
    private String chunkText; // 150-300 token target, per ChunkingService

    @Column(name = "chunk_index")
    private Integer chunkIndex; // position within the original document

    @Column(name = "token_count")
    private Integer tokenCount;

    @Column(name = "vector_store_id", length = 100)
    private String vectorStoreId; // Chroma document id holding the embedding for this chunk

    @Column(name = "is_mock", nullable = false)
    @Builder.Default
    private boolean isMock = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}
