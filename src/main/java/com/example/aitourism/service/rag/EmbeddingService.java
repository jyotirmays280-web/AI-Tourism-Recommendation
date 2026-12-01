package com.example.aitourism.service.rag;
import com.example.aitourism.entity.DocumentChunk;
import com.example.aitourism.repository.VectorChunkRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * RAG Layer.
 * Ingestion-time and query-time embedding calls. At ingestion, each
 * DocumentChunk's text is embedded and written to the configured
 * VectorStore (see VectorStoreConfig); the returned document id is saved
 * back onto the DocumentChunk row (vectorStoreId) so RetrievalService can
 * join a similarity hit back to its database metadata. At query time, this
 * service just delegates similarity search to the VectorStore directly —
 * Spring AI's VectorStore interface embeds the query text internally.
 */
@Slf4j
@Service
public class EmbeddingService {

    private final VectorStore vectorStore;
    private final VectorChunkRepository vectorChunkRepository;

    public EmbeddingService(VectorStore vectorStore, VectorChunkRepository vectorChunkRepository) {
        this.vectorStore = vectorStore;
        this.vectorChunkRepository = vectorChunkRepository;
    }

    /**
     * Embeds and stores a batch of chunks (already persisted as
     * DocumentChunk rows for their metadata). Each chunk's id and
     * destination/category/source metadata ride along in the VectorStore
     * document's metadata map, so retrieval-time filtering doesn't require
     * a MySQL round trip before the similarity search itself.
     */
    public void embedAndStore(List<DocumentChunk> chunks) {
        List<Document> documents = chunks.stream()
                .map(this::toVectorDocument)
                .toList();

        if (documents.isEmpty()) {
            return;
        }

        vectorStore.add(documents);

        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = chunks.get(i);
            chunk.setVectorStoreId(documents.get(i).getId());
            vectorChunkRepository.save(chunk);
        }

        log.info("EmbeddingService: embedded and stored {} chunks.", documents.size());
    }

    private Document toVectorDocument(DocumentChunk chunk) {
        String id = UUID.randomUUID().toString();
        return new Document(id, chunk.getChunkText(), Map.of(
                "chunkId", String.valueOf(chunk.getId()),
                "destinationId", String.valueOf(chunk.getDestinationId()),
                "category", chunk.getCategory() == null ? "" : chunk.getCategory(),
                "isMock", String.valueOf(chunk.isMock())
        ));
    }
}
