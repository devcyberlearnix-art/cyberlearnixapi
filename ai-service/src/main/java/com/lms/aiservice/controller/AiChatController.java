package com.lms.aiservice.controller;

import com.lms.aiservice.dto.AiChatMessageRequest;
import com.lms.aiservice.dto.AiChatMessageResponse;
import com.lms.aiservice.security.JwtTokenFilter;
import com.lms.aiservice.security.StudentIdentityResolver;
import com.lms.aiservice.service.AiConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai/chat")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Chat Contract", description = "Foundational chat contract endpoint with strict security boundaries")
public class AiChatController {

    private final AiConversationService conversationService;
    private final StudentIdentityResolver identityResolver;

    private String extractRawToken(HttpServletRequest request) {
        Object tokenAttr = request.getAttribute(JwtTokenFilter.RAW_TOKEN_ATTRIBUTE);
        if (tokenAttr != null) {
            return tokenAttr.toString();
        }
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    /**
     * Future Question Endpoint Contract (Phase 1 Foundation).
     * Enforces conversation ownership, course enrollment, message length limits, and records audit trail.
     * LLM generation and RAG pipelines are strictly prepared for Phase 2.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Submit Chat Message", description = "Validates identity, ownership, enrollment, retrieves course chunks, and generates grounded response.")
    public ResponseEntity<AiChatMessageResponse> sendMessage(
            @Valid @RequestBody AiChatMessageRequest chatRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        AiChatMessageResponse response = conversationService.processChatMessage(chatRequest, studentId, rawToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/stream", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Stream Chat Message", description = "Streams course-grounded tokens over Server-Sent Events (SSE).")
    public org.springframework.web.servlet.mvc.method.annotation.SseEmitter streamMessage(
            @Valid @RequestBody AiChatMessageRequest chatRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);

        org.springframework.web.servlet.mvc.method.annotation.SseEmitter emitter =
                new org.springframework.web.servlet.mvc.method.annotation.SseEmitter(60_000L);

        Thread.startVirtualThread(() -> {
            try {
                AiChatMessageResponse response = conversationService.processChatMessage(chatRequest, studentId, rawToken);
                String content = response.getContent();
                if (content != null) {
                    // Stream in natural word chunks
                    String[] words = content.split(" ");
                    for (int i = 0; i < words.length; i++) {
                        emitter.send(org.springframework.web.servlet.mvc.method.annotation.SseEmitter.event()
                                .name("token")
                                .data(words[i] + (i < words.length - 1 ? " " : "")));
                        Thread.sleep(15);
                    }
                }
                emitter.send(org.springframework.web.servlet.mvc.method.annotation.SseEmitter.event()
                        .name("complete")
                        .data(response));
                emitter.complete();
            } catch (Exception e) {
                log.error("SSE stream error: {}", e.getMessage());
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }
}

