package com.example.aitourism.repository;
import com.example.aitourism.entity.DocumentChunk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * RAG Layer.
 *
 * Provides metadata access for retrieved vector hits and prepared chunk
 * ingestion. Similarity search itself is delegated to the configured
 * Spring AI VectorStore.
 */
public interface VectorChunkRepository extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByDestinationId(Long destinationId);

    List<DocumentChunk> findByDestinationIdAndCategoryIgnoreCase(Long destinationId, String category);

    Optional<DocumentChunk> findByDestinationIdAndCategoryIgnoreCaseAndChunkIndexAndChunkText(
            Long destinationId, String category, Integer chunkIndex, String chunkText);

    Optional<DocumentChunk> findByVectorStoreId(String vectorStoreId);

    void deleteByDestinationId(Long destinationId); // used by DataLoaderRunner on re-ingest
}
