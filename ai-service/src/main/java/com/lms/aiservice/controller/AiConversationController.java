package com.lms.aiservice.controller;

import com.lms.aiservice.dto.ConversationDetailResponse;
import com.lms.aiservice.dto.ConversationResponse;
import com.lms.aiservice.dto.CreateConversationRequest;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai/conversations")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Conversations", description = "Student-isolated conversation management endpoints")
public class AiConversationController {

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

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Create Learning Conversation", description = "Creates a new conversation scoped to the authenticated student and enrolled course.")
    public ResponseEntity<ConversationResponse> createConversation(
            @Valid @RequestBody CreateConversationRequest createRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        ConversationResponse response = conversationService.createConversation(createRequest, studentId, rawToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "List Student Conversations", description = "Returns all conversations belonging exclusively to the authenticated student.")
    public ResponseEntity<List<ConversationResponse>> getConversations() {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        List<ConversationResponse> responses = conversationService.getStudentConversations(studentId);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{conversationId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Get Conversation Details", description = "Returns conversation messages with strict server-side ownership verification.")
    public ResponseEntity<ConversationDetailResponse> getConversation(
            @PathVariable UUID conversationId) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        ConversationDetailResponse response = conversationService.getConversation(conversationId, studentId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{conversationId}")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Delete Conversation", description = "Deletes conversation with strict server-side ownership verification.")
    public ResponseEntity<Map<String, Object>> deleteConversation(
            @PathVariable UUID conversationId) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        conversationService.deleteConversation(conversationId, studentId);
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "Conversation deleted successfully",
                "conversationId", conversationId.toString()
        ));
    }
}

