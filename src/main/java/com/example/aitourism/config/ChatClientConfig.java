package com.example.aitourism.config;
import com.google.genai.Client;
import com.example.aitourism.service.rag.GeminiChatModel;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RAG / Intelligence Layer.
 * Builds the shared ChatClient used by the RAG chat service. Retrieval and
 * prompt construction are handled explicitly by RetrievalService and
 * PromptBuilder, so no hidden vector search is performed by an advisor.
 */
@Configuration
public class ChatClientConfig {

    private static final String SYSTEM_GUARDRAIL = """
            You are a travel planning assistant for Indian destinations.
            Use supplied prepared context when it is provided. When a request
            explicitly asks for a general-knowledge fallback because no prepared
            context was found, answer cautiously and identify it as unverified.
            Never state real-time availability, ticketing status, live pricing,
            or official travel advisories. If information is not present in the
            supplied context and no fallback is requested, say so plainly.
            Clearly mark any illustrative or mock data as mock.
            """;

    @Bean
    public ChatModel chatModel(
            @Value("${spring.ai.google.genai.api-key}") String apiKey,
            @Value("${spring.ai.google.genai.chat.options.model:gemini-3.5-flash-lite}") String model,
            @Value("${spring.ai.google.genai.chat.options.temperature:0.3}") double temperature) {
        return new GeminiChatModel(Client.builder().apiKey(apiKey).build(), model, temperature);
    }

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder) {
        return builder
                .defaultSystem(SYSTEM_GUARDRAIL)
                .build();
    }
}
