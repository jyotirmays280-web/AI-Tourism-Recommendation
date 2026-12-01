package com.example.aitourism.service.rag;

import com.example.aitourism.entity.DocumentChunk;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * RAG Layer.
 * Splits destination write-ups / FAQ text into 150-300 token chunks with
 * metadata tags. Uses whitespace-token counting (a reasonable proxy for
 * this prototype rather than a real tokenizer) and splits on sentence
 * boundaries so chunks don't cut mid-sentence.
 */
@Service
public class ChunkingService {

    private static final int MIN_TOKENS = 150;
    private static final int MAX_TOKENS = 300;

    /**
     * Chunks raw text into DocumentChunk entities (unsaved — caller
     * persists via VectorChunkRepository after embedding). destinationId,
     * category and sourceId are metadata carried onto every chunk produced
     * from this text so RetrievalService can filter by them later.
     */
    public List<DocumentChunk> chunk(String rawText, Long destinationId, String category,
                                     Long sourceId, boolean isMock) {
        List<DocumentChunk> chunks = new ArrayList<>();
        if (rawText == null || rawText.isBlank()) {
            return chunks;
        }

        String[] sentences = rawText.trim().split("(?<=[.!?])\\s+");
        StringBuilder current = new StringBuilder();
        int currentTokens = 0;
        int chunkIndex = 0;

        for (String sentence : sentences) {
            int sentenceTokens = countTokens(sentence);

            if (currentTokens + sentenceTokens > MAX_TOKENS && currentTokens >= MIN_TOKENS) {
                chunks.add(buildChunk(current.toString().trim(), destinationId, category,
                        sourceId, isMock, chunkIndex++, currentTokens));
                current.setLength(0);
                currentTokens = 0;
            }

            current.append(sentence).append(' ');
            currentTokens += sentenceTokens;
        }

        if (!current.isEmpty()) {
            chunks.add(buildChunk(current.toString().trim(), destinationId, category,
                    sourceId, isMock, chunkIndex, currentTokens));
        }

        return chunks;
    }

    private DocumentChunk buildChunk(String text, Long destinationId, String category,
                                     Long sourceId, boolean isMock, int index, int tokenCount) {
        return DocumentChunk.builder()
                .chunkText(text)
                .destinationId(destinationId)
                .category(category)
                .sourceId(sourceId)
                .isMock(isMock)
                .chunkIndex(index)
                .tokenCount(tokenCount)
                .build();
    }

    private int countTokens(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return text.trim().split("\\s+").length;
    }
}
