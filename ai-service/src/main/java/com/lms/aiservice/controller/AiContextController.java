package com.lms.aiservice.controller;

import com.lms.aiservice.dto.ResolveContextRequest;
import com.lms.aiservice.dto.ResolvedContextResponse;
import com.lms.aiservice.dto.StudentAiProfileResponse;
import com.lms.aiservice.security.JwtTokenFilter;
import com.lms.aiservice.security.StudentIdentityResolver;
import com.lms.aiservice.service.AiContextService;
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
@RequestMapping("/api/v1/ai/context")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Context", description = "Student context and learning page resolution endpoints")
public class AiContextController {

    private final AiContextService contextService;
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

    @GetMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Get Student AI Profile Context", description = "Returns authorized contextual summary for the authenticated student. Identity derived strictly from JWT.")
    public ResponseEntity<StudentAiProfileResponse> getStudentAiProfile(HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        StudentAiProfileResponse profile = contextService.getStudentAiProfile(studentId, rawToken);
        return ResponseEntity.ok(profile);
    }

    @PostMapping("/resolve")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Resolve Learning Page Context", description = "Resolves course, lecture, quiz, or assignment context against active student enrollment.")
    public ResponseEntity<ResolvedContextResponse> resolveContext(
            @Valid @RequestBody ResolveContextRequest resolveRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        ResolvedContextResponse response = contextService.resolveContext(resolveRequest, studentId, rawToken);
        return ResponseEntity.ok(response);
    }
}

