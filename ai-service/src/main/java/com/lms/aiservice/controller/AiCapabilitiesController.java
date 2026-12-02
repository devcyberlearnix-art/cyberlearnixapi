package com.lms.aiservice.controller;

import com.lms.aiservice.dto.*;
import com.lms.aiservice.security.JwtTokenFilter;
import com.lms.aiservice.security.StudentIdentityResolver;
import com.lms.aiservice.service.AiCapabilitiesService;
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
@RequestMapping("/api/v1/ai/capabilities")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Capabilities", description = "Student-centric AI modular capabilities (Tutor, Lecture Assistant, Coding Mentor, Practice Quiz, Notes, Career Roadmap, Interview)")
public class AiCapabilitiesController {

    private final AiCapabilitiesService capabilitiesService;
    private final StudentIdentityResolver identityResolver;

    private String extractRawToken(HttpServletRequest request) {
        Object tokenAttr = request.getAttribute(JwtTokenFilter.RAW_TOKEN_ATTRIBUTE);
        if (tokenAttr != null) return tokenAttr.toString();
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) return header.substring(7);
        return null;
    }

    @PostMapping("/explain")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Learning Tutor - Explain Topic", description = "Explains concept grounded in course material at requested difficulty.")
    public ResponseEntity<CapabilityResponse> explainTopic(
            @Valid @RequestBody ExplainTopicRequest explainRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.explainTopic(studentId, explainRequest, rawToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/summarize")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Lecture Assistant - Summarize", description = "Summarizes lecture content and key concepts.")
    public ResponseEntity<CapabilityResponse> summarizeLecture(
            @Valid @RequestBody SummarizeLectureRequest summarizeRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.summarizeLecture(studentId, summarizeRequest, rawToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/code-review")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Coding Mentor - Review & Debug", description = "Reviews code, explains errors, and offers progressive hints grounded in course patterns.")
    public ResponseEntity<CapabilityResponse> reviewCode(
            @Valid @RequestBody CodeReviewRequest codeRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.reviewCode(studentId, codeRequest, rawToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/practice-quiz")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Practice Assistant - Generate Quiz", description = "Creates practice questions based on approved lecture content.")
    public ResponseEntity<CapabilityResponse> generatePracticeQuiz(
            @Valid @RequestBody GeneratePracticeQuizRequest quizRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.generatePracticeQuiz(studentId, quizRequest, rawToken);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/notes")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Notes Assistant - Generate Notes", description = "Generates study notes, definitions, or flashcard content.")
    public ResponseEntity<CapabilityResponse> generateNotes(
            @Valid @RequestBody GenerateNotesRequest notesRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.generateNotes(studentId, notesRequest, rawToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/career-roadmap")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Career Mentor - Roadmap", description = "Maps career goal against student progress and recommended Asivo courses.")
    public ResponseEntity<CapabilityResponse> getCareerRoadmap(
            @RequestParam String goal,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.getCareerRoadmap(studentId, goal, rawToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/interview-practice")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "AI Interview Prep - Mock Questions", description = "Provides technical interview questions grounded in course material.")
    public ResponseEntity<CapabilityResponse> getInterviewPractice(
            @RequestParam Long courseId,
            @RequestParam String topic,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        CapabilityResponse response = capabilitiesService.getInterviewPractice(studentId, courseId, topic, rawToken);
        return ResponseEntity.ok(response);
    }
}

