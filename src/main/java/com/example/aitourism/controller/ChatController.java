package com.example.aitourism.controller;

import com.example.aitourism.dto.Request.ChatQueryRequest;
import com.example.aitourism.dto.Response.ChatAnswerResponse;
import com.example.aitourism.service.rag.RagChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Application Layer — Destination Q&A + Sarvam Indic AI touchpoint.
 * Lightweight controller that currently delegates to lower layers via
 * RetrievalService. Full chat pipeline is implemented elsewhere; this
 * controller returns a placeholder success response until that wiring is
 * completed.
 */
@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chat", description = "Grounded destination Q&A, Hindi/Hinglish/English")
public class ChatController {

    private final RagChatService ragChatService;

    public ChatController(RagChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    @Operation(summary = "Ask a grounded travel question; returns cited sources and a mock/caveat flag")
    @PostMapping("/query")
    public ResponseEntity<ChatAnswerResponse> query(@Valid @RequestBody ChatQueryRequest request) {
        ChatAnswerResponse resp = ragChatService.ask(request);
        return ResponseEntity.ok(resp);
    }
}
