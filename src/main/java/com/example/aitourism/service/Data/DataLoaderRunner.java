package com.example.aitourism.service.data;
import com.example.aitourism.entity.DocumentChunk;
import com.example.aitourism.entity.Attraction;
import com.example.aitourism.entity.Destination;
import com.example.aitourism.repository.AttractionRepository;
import com.example.aitourism.repository.DestinationRepository;
import com.example.aitourism.repository.VectorChunkRepository;
import com.example.aitourism.service.rag.EmbeddingService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Loads prepared attractions and document chunks idempotently at startup.
 *
 * Expected CSV header:
 * destination,name,category,description,duration,accessibility,seasonal,
 * latitude,longitude,transport_hints,family_friendly
 */
@Slf4j
@Component
@Profile("!test")
public class DataLoaderRunner implements CommandLineRunner {

    private final DestinationRepository destinationRepository;
    private final AttractionRepository attractionRepository;
    private final com.example.aitourism.service.data.DataCleaningService dataCleaningService;
    private final VectorChunkRepository vectorChunkRepository;
    private final EmbeddingService embeddingService;
    private final ObjectMapper objectMapper;

    public DataLoaderRunner(DestinationRepository destinationRepository,
                            AttractionRepository attractionRepository,
                            com.example.aitourism.service.data.DataCleaningService dataCleaningService,
                            VectorChunkRepository vectorChunkRepository,
                            EmbeddingService embeddingService,
                            ObjectMapper objectMapper) {
        this.destinationRepository = destinationRepository;
        this.attractionRepository = attractionRepository;
        this.dataCleaningService = dataCleaningService;
        this.vectorChunkRepository = vectorChunkRepository;
        this.embeddingService = embeddingService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void run(String... args) {
        loadAttractions("Data/Prepared/Attractions-prepared.csv");
        loadDocumentChunks("Data/Prepared/documents_chunks.jsonl");
    }

    private void loadDocumentChunks(String classpathJsonl) {
        ClassPathResource resource = new ClassPathResource(classpathJsonl);
        if (!resource.exists()) {
            log.warn("Prepared document chunks not found at classpath:{} — skipping ingestion.", classpathJsonl);
            return;
        }

        List<DocumentChunk> chunksToEmbed = new ArrayList<>();
        Set<Long> chunkIdsToEmbed = new HashSet<>();
        int inserted = 0;
        int alreadyPresent = 0;
        int lineNumber = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.isBlank()) continue;

                PreparedDocumentChunk prepared;
                try {
                    prepared = objectMapper.readValue(line, PreparedDocumentChunk.class);
                } catch (JsonProcessingException e) {
                    throw new IllegalStateException(
                            "Invalid prepared document chunk at " + classpathJsonl + ":" + lineNumber, e);
                }
                if (prepared == null
                        || prepared.destination() == null || prepared.destination().isBlank()
                        || prepared.category() == null || prepared.category().isBlank()
                        || prepared.chunkText() == null || prepared.chunkText().isBlank()) {
                    throw new IllegalStateException(
                            "Prepared document chunk is missing destination, category, or text at "
                                    + classpathJsonl + ":" + lineNumber);
                }

                Destination destination = upsertDestination(prepared.destination().trim());
                String category = prepared.category().trim();
                var existing = vectorChunkRepository
                        .findByDestinationIdAndCategoryIgnoreCaseAndChunkIndexAndChunkText(
                                destination.getId(), category, prepared.chunkIndex(), prepared.chunkText());

                if (existing.isPresent()) {
                    DocumentChunk existingChunk = existing.get();
                    if (existingChunk.getVectorStoreId() == null) {
                        if (chunkIdsToEmbed.add(existingChunk.getId())) {
                            chunksToEmbed.add(existingChunk);
                        }
                    } else {
                        alreadyPresent++;
                    }
                    continue;
                }

                DocumentChunk chunk = vectorChunkRepository.save(DocumentChunk.builder()
                        .destinationId(destination.getId())
                        .category(category)
                        .chunkText(prepared.chunkText())
                        .chunkIndex(prepared.chunkIndex())
                        .tokenCount(prepared.tokenCount())
                        .isMock(prepared.isMock())
                        .build());
                chunksToEmbed.add(chunk);
                chunkIdsToEmbed.add(chunk.getId());
                inserted++;
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed reading prepared document chunks " + classpathJsonl, e);
        }

        embeddingService.embedAndStore(chunksToEmbed);
        log.info("DataLoaderRunner: {} document chunks inserted, {} already embedded.",
                inserted, alreadyPresent);
    }

    private void loadAttractions(String classpathCsv) {
        ClassPathResource resource = new ClassPathResource(classpathCsv);
        if (!resource.exists()) {
            log.warn("Prepared attraction dataset not found at classpath:{} — skipping ingestion.", classpathCsv);
            return;
        }

        int inserted = 0;
        int skipped = 0;

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {

            String header = reader.readLine();
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;

                List<String> cols = splitCsvLine(line);
                if (cols.size() < 6) {
                    log.warn("Skipping malformed row (expected 6 columns, got {}): {}", cols.size(), line);
                    skipped++;
                    continue;
                }

                String destinationName = cols.get(0).trim();
                Destination destination = upsertDestination(destinationName);

                String cleanedName = dataCleaningService.cleanName(cols.get(1));
                if (attractionRepository.findByDestinationId(destination.getId()).stream()
                        .anyMatch(a -> a.getName().equalsIgnoreCase(cleanedName))) {
                    skipped++;
                    continue;
                }

                Attraction attraction = Attraction.builder()
                        .destinationId(destination.getId())
                        .name(cleanedName)
                        .category(dataCleaningService.mapCategory(cols.get(2)))
                        .indicativeDurationMinutes(dataCleaningService.parseDurationMinutes(cols.get(3)))
                        .accessibilityNotes(dataCleaningService.cleanAccessibilityNotes(cols.get(4)))
                        .isMock(Boolean.parseBoolean(cols.get(5).trim()))
                        .build();

                attractionRepository.save(attraction);
                inserted++;
            }
        } catch (IOException e) {
            log.error("Failed reading prepared attraction dataset {}: {}", classpathCsv, e.getMessage(), e);
            return;
        }

        log.info("DataLoaderRunner: {} attractions inserted, {} skipped (already present or malformed).",
                inserted, skipped);
    }

    private Destination upsertDestination(String name) {
        return destinationRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> destinationRepository.save(
                        Destination.builder().name(name).isMock(true).build()));
    }

    private Double parseDoubleOrNull(String raw) {
        try {
            return (raw == null || raw.isBlank()) ? null : Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Minimal CSV split honoring double-quoted fields with embedded commas. */
    private List<String> splitCsvLine(String line) {
        List<String> result = new java.util.ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        result.add(field.toString());
        return result;
    }

    private record PreparedDocumentChunk(
            String destination,
            String category,
            Integer chunkIndex,
            Integer tokenCount,
            boolean isMock,
            String chunkText) {
    }
}
