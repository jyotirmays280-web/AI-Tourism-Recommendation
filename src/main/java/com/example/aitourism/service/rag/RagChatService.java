package com.example.aitourism.service.rag;

import com.example.aitourism.dto.Request.ChatQueryRequest;
import com.example.aitourism.dto.Response.ChatAnswerResponse;
import com.example.aitourism.entity.Destination;
import com.example.aitourism.entity.DocumentChunk;
import com.example.aitourism.repository.DestinationRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RagChatService {

    private final RetrievalService retrievalService;
    private final PromptBuilder promptBuilder;
    private final ChatClient chatClient;
    private final DestinationRepository destinationRepository;

    public RagChatService(RetrievalService retrievalService, PromptBuilder promptBuilder, ChatClient chatClient,
                          DestinationRepository destinationRepository) {
        this.retrievalService = retrievalService;
        this.promptBuilder = promptBuilder;
        this.chatClient = chatClient;
        this.destinationRepository = destinationRepository;
    }

    public ChatAnswerResponse ask(ChatQueryRequest request) {
        String question = request.question() == null ? "" : request.question();
        var rr = retrievalService.search(
                question,
                request.destinationId(),
                request.category());

        boolean usedGeneralKnowledgeFallback = rr.chunks().isEmpty();
        String destination = !usedGeneralKnowledgeFallback || request.destinationId() == null ? null
                : destinationRepository.findById(request.destinationId()).map(Destination::getName).orElse(null);
        String prompt = usedGeneralKnowledgeFallback
                ? promptBuilder.buildGeneralKnowledgeFallbackPrompt(question, destination, request.category())
                : promptBuilder.buildDestinationQaPrompt(question, rr.chunks());

        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        List<String> sourceIds = rr.chunks().stream()
                .map(c -> c.isMock() ? "MOCK" : "source-" + c.getSourceId())
                .collect(Collectors.toList());

        boolean anyMock = rr.chunks().stream().anyMatch(DocumentChunk::isMock);
        if (usedGeneralKnowledgeFallback) {
            answer += "\n\nNote: This is general information and was not verified against the application's prepared tourism data.";
        }

        return new ChatAnswerResponse(answer, sourceIds, anyMock, usedGeneralKnowledgeFallback, null);
    }
}
