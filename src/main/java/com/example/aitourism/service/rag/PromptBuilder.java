package com.example.aitourism.service.rag;
import com.example.aitourism.entity.DocumentChunk;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * RAG Layer.
 * Loads the versioned .st template files from resources/prompts/ and
 * merges retrieved chunks + trip context into the grounded prompt actually
 * sent to the ChatClient. Keeping the template text in resources/ (rather
 * than a Java string constant) is what makes it the "mentor-reviewable
 * prompt template file" artifact named in the architecture doc.
 */
@Service
public class PromptBuilder {

    public String buildDestinationQaPrompt(String question, List<DocumentChunk> retrievedChunks) {
        String template = loadTemplate("prompts/destination-qa-prompt.st");
        String context = formatChunks(retrievedChunks);
        return new PromptTemplate(template).render(Map.of("question", question, "context", context));
    }

    public String buildGeneralKnowledgeFallbackPrompt(String question, String destination, String category) {
        String scope = destination == null || destination.isBlank() ? "" : "Destination: " + destination + "\n";
        if (category != null && !category.isBlank()) {
            scope += "Category: " + category + "\n";
        }
        return """
                No relevant prepared tourism data was found for this question.
                Answer cautiously using your general knowledge, and do not imply the answer
                came from the application's prepared data. Do not claim real-time availability,
                ticket status, pricing, or official travel advice. If you do not know, say so.
                Start or end the answer with a clear note that it is general information and
                has not been verified against the application's tourism data.

                %sTraveller's question:
                %s
                """.formatted(scope, question);
    }

    public String buildItineraryGenerationPrompt(String destination, String interests, String tripBrief,
                                                 List<DocumentChunk> retrievedChunks) {
        String template = loadTemplate("prompts/itinerary-generation-prompt.st");
        String context = formatChunks(retrievedChunks);
        return new PromptTemplate(template).render(Map.of(
                "destination", destination,
                "interests", interests,
                "tripBrief", tripBrief,
                "context", context
        ));
    }

    public String buildTripSummaryPrompt(String itineraryText) {
        String template = loadTemplate("prompts/trip-summary-prompt.st");
        return new PromptTemplate(template).render(Map.of("itinerary", itineraryText));
    }

    public String buildAlternateRecommendationPrompt(String originalAttraction, String constraintReason,
                                                     List<DocumentChunk> retrievedChunks) {
        String template = loadTemplate("prompts/alternate-recommendation-prompt.st");
        String context = formatChunks(retrievedChunks);
        return new PromptTemplate(template).render(Map.of(
                "originalAttraction", originalAttraction,
                "constraintReason", constraintReason,
                "context", context
        ));
    }

    private String formatChunks(List<DocumentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) {
            return "No prepared context was retrieved for this query.";
        }
        return chunks.stream()
                .map(c -> "- [" + (c.isMock() ? "MOCK" : "source-" + c.getSourceId()) + "] " + c.getChunkText())
                .collect(Collectors.joining("\n"));
    }

    private String loadTemplate(String classpathLocation) {
        try {
            return StreamUtils.copyToString(
                    new ClassPathResource(classpathLocation).getInputStream(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Missing prompt template on classpath: " + classpathLocation, e);
        }
    }
}
