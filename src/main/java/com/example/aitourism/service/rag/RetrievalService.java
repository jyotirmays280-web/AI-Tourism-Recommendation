package com.example.aitourism.service.rag;
import com.example.aitourism.entity.DocumentChunk;
import com.example.aitourism.repository.VectorChunkRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * RAG Layer.
 * search(query, filters) -&gt; top-k similarity search scoped to
 * destination/category. Delegates the vector similarity search itself to
 * the Chroma-backed VectorStore, then resolves each hit's Document back to
 * its DocumentChunk row (for full chunk text, sourceId, isMock) via the
 * chunkId carried in the vector document's metadata.
 */
@Slf4j
@Service
public class RetrievalService {

    private static final int DEFAULT_TOP_K = 5;
    private static final double SIMILARITY_THRESHOLD = 0.5;

    private final VectorStore vectorStore;
    private final VectorChunkRepository vectorChunkRepository;

    public RetrievalService(VectorStore vectorStore, VectorChunkRepository vectorChunkRepository) {
        this.vectorStore = vectorStore;
        this.vectorChunkRepository = vectorChunkRepository;
    }

    public record RetrievalResult(List<DocumentChunk> chunks, double topSimilarityScore) {
    }

    /**
     * Retrieves the top-k chunks for a query, optionally scoped to a
     * destination and/or category via the VectorStore's metadata filter
     * expression. Chunks below SIMILARITY_THRESHOLD are dropped entirely
     * rather than passed to the prompt — PromptBuilder should only ever see
     * genuinely relevant context.
     */
    public RetrievalResult search(String query, Long destinationId, String category) {
        StringBuilder filterExpression = new StringBuilder();
        if (destinationId != null) {
            filterExpression.append("destinationId == '").append(destinationId).append("'");
        }
        if (category != null && !category.isBlank()) {
            if (filterExpression.length() > 0) filterExpression.append(" && ");
            filterExpression.append("category == '").append(category).append("'");
        }

        SearchRequest request = SearchRequest.query(query)
                .withTopK(DEFAULT_TOP_K)
                .withSimilarityThreshold(SIMILARITY_THRESHOLD);
        if (filterExpression.length() > 0) {
            request = request.withFilterExpression(filterExpression.toString());
        }

        List<Document> hits = vectorStore.similaritySearch(request);

        List<DocumentChunk> resolvedChunks = hits.stream()
                .map(this::resolveChunk)
                .flatMap(Optional::stream)
                .toList();

        double topScore = hits.stream()
                .findFirst()
                .map(d -> d.getMetadata().get("distance") != null
                        ? 1.0 - Double.parseDouble(String.valueOf(d.getMetadata().get("distance")))
                        : 1.0)
                .orElse(0.0);

        if (resolvedChunks.isEmpty()) {
            log.info("RetrievalService: no chunks above similarity threshold for query '{}'", query);
        }

        return new RetrievalResult(resolvedChunks, topScore);
    }

    private Optional<DocumentChunk> resolveChunk(Document doc) {
        Object chunkIdRaw = doc.getMetadata().get("chunkId");
        if (chunkIdRaw == null) {
            return Optional.empty();
        }
        try {
            Long chunkId = Long.parseLong(String.valueOf(chunkIdRaw));
            return vectorChunkRepository.findById(chunkId);
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
