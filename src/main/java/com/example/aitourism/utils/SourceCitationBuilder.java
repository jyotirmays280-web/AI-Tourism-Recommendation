package com.example.aitourism.utils;

import com.example.aitourism.entity.Attraction;
import com.example.aitourism.entity.DocumentChunk;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Responsible AI Layer.
 * Attaches sourceIds + isMock to every recommendation/itinerary/chat
 * response so nothing is presented without traceability back to
 * SourceRegister (or explicitly marked as team-curated mock data).
 */
@Component
public class SourceCitationBuilder {

    public List<String> citeAttraction(Attraction attraction) {
        if (attraction.getSourceId() == null) {
            return List.of(attraction.isMock() ? "mock-data" : "source-unrecorded");
        }
        return List.of("source-" + attraction.getSourceId());
    }

    public List<String> citeChunks(List<DocumentChunk> chunks) {
        return chunks.stream()
                .map(c -> c.getSourceId() != null ? "source-" + c.getSourceId() : "mock-data")
                .distinct()
                .toList();
    }

    public boolean isAnyMock(List<DocumentChunk> chunks) {
        return chunks.stream().anyMatch(DocumentChunk::isMock);
    }
}
