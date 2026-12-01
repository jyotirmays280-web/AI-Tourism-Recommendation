package com.example.aitourism.service.rag;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.ChatOptionsBuilder;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class GeminiChatModel implements ChatModel {

    private final Client client;
    private final String model;
    private final float temperature;
    private final ChatOptions defaultOptions;

    public GeminiChatModel(Client client, String model, double temperature) {
        this.client = client;
        this.model = model;
        this.temperature = (float) temperature;
        this.defaultOptions = ChatOptionsBuilder.builder()
                .withModel(model)
                .withTemperature(temperature)
                .build();
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        String systemInstruction = prompt.getInstructions().stream()
                .filter(message -> message.getMessageType() == MessageType.SYSTEM)
                .map(Message::getContent)
                .collect(Collectors.joining("\n"));

        List<Content> contents = new ArrayList<>();
        for (Message message : prompt.getInstructions()) {
            if (message.getMessageType() == MessageType.SYSTEM) {
                continue;
            }
            String role = message.getMessageType() == MessageType.ASSISTANT ? "model" : "user";
            contents.add(Content.builder()
                    .role(role)
                    .parts(Part.fromText(message.getContent()))
                    .build());
        }

        if (contents.isEmpty()) {
            throw new IllegalArgumentException("Gemini chat prompt must contain a non-system message");
        }

        ChatOptions requestOptions = prompt.getOptions();
        String requestModel = requestOptions != null && requestOptions.getModel() != null
                ? requestOptions.getModel()
                : this.model;
        float requestTemperature = requestOptions != null && requestOptions.getTemperature() != null
                ? requestOptions.getTemperature().floatValue()
                : this.temperature;
        GenerateContentConfig.Builder configBuilder = GenerateContentConfig.builder()
                .temperature(requestTemperature);
        if (!systemInstruction.isBlank()) {
            configBuilder.systemInstruction(Content.fromParts(Part.fromText(systemInstruction)));
        }

        GenerateContentResponse response = this.client.models.generateContent(
                requestModel, contents, configBuilder.build());
        String answer = response.text();
        if (answer == null || answer.isBlank()) {
            throw new IllegalStateException("Gemini returned no chat response text");
        }
        return new ChatResponse(List.of(new Generation(answer)));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        return Flux.defer(() -> Flux.just(call(prompt)));
    }

    @Override
    public ChatOptions getDefaultOptions() {
        return this.defaultOptions;
    }
}
