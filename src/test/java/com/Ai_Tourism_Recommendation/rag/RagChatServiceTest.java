package com.Ai_Tourism_Recommendation.rag;

import com.example.aitourism.dto.Request.ChatQueryRequest;
import com.example.aitourism.dto.Response.ChatAnswerResponse;
import com.example.aitourism.entity.Destination;
import com.example.aitourism.repository.DestinationRepository;
import com.example.aitourism.repository.VectorChunkRepository;
import com.example.aitourism.service.rag.PromptBuilder;
import com.example.aitourism.service.rag.RagChatService;
import com.example.aitourism.service.rag.RetrievalService;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

class RagChatServiceTest {

    @Test
    void usesAndMarksGeneralKnowledgeFallbackWhenNoChunksAreRetrieved() {
        VectorStore vectorStore = mock(VectorStore.class);
        when(vectorStore.similaritySearch(any(SearchRequest.class))).thenReturn(java.util.List.of());
        RetrievalService retrievalService = new RetrievalService(vectorStore, mock(VectorChunkRepository.class));
        DestinationRepository destinationRepository = mock(DestinationRepository.class);
        when(destinationRepository.findById(1L))
                .thenReturn(Optional.of(Destination.builder().id(1L).name("Jaipur").build()));

        ChatClient chatClient = mock(ChatClient.class);
        ChatClient.ChatClientRequestSpec requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        ChatClient.CallResponseSpec callResponse = mock(ChatClient.CallResponseSpec.class);
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(callResponse);
        when(callResponse.content()).thenReturn("Jaipur is in Rajasthan.");

        RagChatService service = new RagChatService(
                retrievalService, new PromptBuilder(), chatClient, destinationRepository);
        ChatAnswerResponse response = service.ask(new ChatQueryRequest("Where is Jaipur?", 1L, null));

        assertEquals(java.util.List.of(), response.sourceIds());
        assertFalse(response.isMock());
        assertTrue(response.lowConfidenceCaveat());
        assertTrue(response.answer().contains("general information"));
        verify(requestSpec).user(org.mockito.ArgumentMatchers.<String>argThat(prompt ->
                prompt.contains("using your general knowledge")
                        && prompt.contains("Destination: Jaipur")
                        && prompt.contains("Where is Jaipur?")));
    }
}
