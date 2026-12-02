package com.lms.aiservice.controller;

import com.lms.aiservice.dto.CreateStudyPlanRequest;
import com.lms.aiservice.dto.LearningSummaryResponse;
import com.lms.aiservice.dto.StudyPlanResponse;
import com.lms.aiservice.dto.WeakTopicDto;
import com.lms.aiservice.entity.AiFeedback;
import com.lms.aiservice.repository.AiFeedbackRepository;
import com.lms.aiservice.security.JwtTokenFilter;
import com.lms.aiservice.security.StudentIdentityResolver;
import com.lms.aiservice.service.LearningIntelligenceService;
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
@RequestMapping("/api/v1/ai/learning")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Learning Intelligence", description = "Student learning summaries, weak topics, study plans, and recommendations")
public class AiLearningController {

    private final LearningIntelligenceService learningIntelligenceService;
    private final StudentIdentityResolver identityResolver;
    private final AiFeedbackRepository feedbackRepository;

    private String extractRawToken(HttpServletRequest request) {
        Object tokenAttr = request.getAttribute(JwtTokenFilter.RAW_TOKEN_ATTRIBUTE);
        if (tokenAttr != null) return tokenAttr.toString();
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) return header.substring(7);
        return null;
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Get Course Learning Summary", description = "Returns progress, weak topics, and next recommended lecture.")
    public ResponseEntity<LearningSummaryResponse> getLearningSummary(
            @RequestParam Long courseId,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        LearningSummaryResponse summary = learningIntelligenceService.getLearningSummary(studentId, courseId, rawToken);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/weak-topics")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Get Weak Topics", description = "Returns identified weak areas and revision modules.")
    public ResponseEntity<List<WeakTopicDto>> getWeakTopics(
            @RequestParam Long courseId,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        LearningSummaryResponse summary = learningIntelligenceService.getLearningSummary(studentId, courseId, rawToken);
        return ResponseEntity.ok(summary.getWeakTopics());
    }

    @PostMapping("/study-plans")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Create Study Plan", description = "Generates a structured, milestone-based study plan.")
    public ResponseEntity<StudyPlanResponse> createStudyPlan(
            @Valid @RequestBody CreateStudyPlanRequest createRequest,
            HttpServletRequest request) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        String rawToken = extractRawToken(request);
        StudyPlanResponse plan = learningIntelligenceService.createStudyPlan(studentId, createRequest, rawToken);
        return ResponseEntity.ok(plan);
    }

    @GetMapping("/study-plans")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Get Student Study Plans", description = "Lists study plans created for the student.")
    public ResponseEntity<List<StudyPlanResponse>> getStudyPlans(
            @RequestParam(required = false) Long courseId) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        List<StudyPlanResponse> plans = learningIntelligenceService.getStudentStudyPlans(studentId, courseId);
        return ResponseEntity.ok(plans);
    }

    @PostMapping("/feedback")
    @PreAuthorize("hasAnyRole('STUDENT', 'USER', 'INSTRUCTOR', 'MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN')")
    @Operation(summary = "Record AI Feedback", description = "Records student rating and optional comments on an AI answer.")
    public ResponseEntity<Map<String, Object>> recordFeedback(
            @RequestBody Map<String, Object> body) {
        UUID studentId = identityResolver.getAuthenticatedStudentId();
        UUID messageUuid = UUID.fromString(body.get("messageUuid").toString());
        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = body.get("comment") != null ? body.get("comment").toString() : null;

        AiFeedback feedback = AiFeedback.builder()
                .studentId(studentId)
                .messageUuid(messageUuid)
                .rating(rating)
                .comment(comment)
                .build();
        feedbackRepository.save(feedback);

        return ResponseEntity.ok(Map.of("success", true, "feedbackId", feedback.getFeedbackUuid()));
    }
}

