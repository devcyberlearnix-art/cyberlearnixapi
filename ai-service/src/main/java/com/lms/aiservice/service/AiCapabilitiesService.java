package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.dto.*;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.entity.AiMessage;
import com.lms.aiservice.repository.AiConversationRepository;
import com.lms.aiservice.repository.AiMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiCapabilitiesService {

    private final StudentAuthorizationService authorizationService;
    private final VectorSearchService vectorSearchService;
    private final AiModelGateway aiModelGateway;
    private final LmsCourseClient courseClient;
    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;

    @Transactional
    public CapabilityResponse explainTopic(UUID studentId, ExplainTopicRequest request, String bearerToken) {
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        String query = "Explain " + request.getTopic() + " at " + request.getDifficultyLevel() + " level with practical examples";
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                request.getCourseId(), null, request.getTopic(), VectorSearchService.DEFAULT_TOP_K, VectorSearchService.DEFAULT_SIMILARITY_THRESHOLD
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, request.getCourseId(), query, chunks, "AI Learning Tutor", ""
        );

        UUID convId = recordCapabilityInteraction(studentId, request.getCourseId(), request.getConversationId(),
                "Topic Explanation: " + request.getTopic(), query, answer.getAnswer(), "TUTOR");

        return CapabilityResponse.builder()
                .capability("AI_LEARNING_TUTOR")
                .title("Explanation: " + request.getTopic())
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .conversationId(convId)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional
    public CapabilityResponse summarizeLecture(UUID studentId, SummarizeLectureRequest request, String bearerToken) {
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        String query = "Summarize the key objectives, concepts, and takeaways of this lecture";
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                request.getCourseId(), request.getLectureId(), query, 6, 0.20
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, request.getCourseId(), query, chunks, "AI Course and Lecture Assistant", ""
        );

        UUID convId = recordCapabilityInteraction(studentId, request.getCourseId(), request.getConversationId(),
                "Lecture Summary (Lecture #" + request.getLectureId() + ")", query, answer.getAnswer(), "LECTURE_ASSISTANT");

        return CapabilityResponse.builder()
                .capability("AI_LECTURE_ASSISTANT")
                .title("Lecture Summary")
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .conversationId(convId)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional
    public CapabilityResponse reviewCode(UUID studentId, CodeReviewRequest request, String bearerToken) {
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        String query = "Review this code and diagnose: " + (request.getErrorMessage() != null ? request.getErrorMessage() : "Logic and syntax analysis") + "\n```\n" + request.getCodeSnippet() + "\n```";
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                request.getCourseId(), request.getLectureId(), request.getCodeSnippet().substring(0, Math.min(200, request.getCodeSnippet().length())),
                VectorSearchService.DEFAULT_TOP_K, 0.25
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, request.getCourseId(), query, chunks, "AI Coding Mentor", ""
        );

        UUID convId = recordCapabilityInteraction(studentId, request.getCourseId(), request.getConversationId(),
                "Code Review & Debugging", query, answer.getAnswer(), "CODING_MENTOR");

        return CapabilityResponse.builder()
                .capability("AI_CODING_MENTOR")
                .title("Code Review & Diagnostic Feedback")
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .conversationId(convId)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional
    public CapabilityResponse generatePracticeQuiz(UUID studentId, GeneratePracticeQuizRequest request, String bearerToken) {
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        String query = "Generate " + request.getQuestionCount() + " " + request.getDifficulty() + " level practice questions grounded in this course content";
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                request.getCourseId(), request.getLectureId(), "practice questions key concepts",
                request.getQuestionCount() * 2, 0.25
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, request.getCourseId(), query, chunks, "AI Practice and Assessment Assistant", ""
        );

        UUID convId = recordCapabilityInteraction(studentId, request.getCourseId(), request.getConversationId(),
                "Practice Quiz (" + request.getDifficulty() + ")", query, answer.getAnswer(), "QUIZ_ASSISTANT");

        return CapabilityResponse.builder()
                .capability("AI_PRACTICE_ASSISTANT")
                .title("Practice Checkpoint Assessment")
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .conversationId(convId)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional
    public CapabilityResponse generateNotes(UUID studentId, GenerateNotesRequest request, String bearerToken) {
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        String query = "Create structured study revision notes and key definitions formatted as " + request.getFormat();
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                request.getCourseId(), request.getLectureId(), "key definitions study notes core principles",
                6, 0.20
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, request.getCourseId(), query, chunks, "AI Notes and Summarization", ""
        );

        UUID convId = recordCapabilityInteraction(studentId, request.getCourseId(), request.getConversationId(),
                "Revision Notes (" + request.getFormat() + ")", query, answer.getAnswer(), "NOTES_ASSISTANT");

        return CapabilityResponse.builder()
                .capability("AI_NOTES_ASSISTANT")
                .title("Revision Notes & Definitions")
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .conversationId(convId)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional(readOnly = true)
    public CapabilityResponse getCareerRoadmap(UUID studentId, String careerGoal, String bearerToken) {
        List<Map<String, Object>> enrollments = courseClient.getStudentEnrollments(studentId, bearerToken);
        StringBuilder enrolledList = new StringBuilder();
        for (Map<String, Object> e : enrollments) {
            enrolledList.append("- ").append(e.get("courseTitle")).append("\n");
        }

        StringBuilder content = new StringBuilder();
        content.append("### Personalized Asivo Career Roadmap: ").append(careerGoal).append("\n\n");
        content.append("#### Completed / Enrolled Course Credentials\n");
        if (enrolledList.length() > 0) {
            content.append(enrolledList);
        } else {
            content.append("No active courses enrolled yet.\n");
        }
        content.append("\n#### Recommended Course Pathways on Asivo\n");
        content.append("1. **Java and Python Programming Foundations** (Course 300) — Master OOP, collections, and core syntax.\n");
        content.append("2. **Spring Boot Essentials & Microservices** (Course 1100 & 1200) — Build REST APIs and distributed architectures.\n");
        content.append("3. **Spring Data JPA & PostgreSQL Mastery** (Course 1400) — Persistence layers, indexing, and transactional boundaries.\n\n");
        content.append("#### Practical Capstone Project Advice\n");
        content.append("- Build an end-to-end LMS microservice module incorporating JWT auth, Docker Compose, and unit test suites.\n");

        return CapabilityResponse.builder()
                .capability("AI_CAREER_MENTOR")
                .title("Career Roadmap: " + careerGoal)
                .content(content.toString())
                .sources(List.of("Asivo LMS Course Catalog", "Verified Student Learning Records"))
                .grounded(true)
                .tokensUsed(80)
                .timestamp(Instant.now())
                .build();
    }

    @Transactional
    public CapabilityResponse getInterviewPractice(UUID studentId, Long courseId, String topic, String bearerToken) {
        authorizationService.validateEnrollment(studentId, courseId, bearerToken);

        String query = "Provide 3 technical interview questions with follow-ups regarding " + topic + " from this course";
        List<RetrievedChunkDto> chunks = vectorSearchService.search(
                courseId, null, topic, VectorSearchService.DEFAULT_TOP_K, VectorSearchService.DEFAULT_SIMILARITY_THRESHOLD
        );

        GroundedAnswerDto answer = aiModelGateway.generateGroundedResponse(
                studentId, courseId, query, chunks, "AI Interview Preparation Assistant", ""
        );

        return CapabilityResponse.builder()
                .capability("AI_INTERVIEW_PREP")
                .title("Technical Interview Practice: " + topic)
                .content(answer.getAnswer())
                .sources(answer.getSources())
                .grounded(answer.isGrounded())
                .tokensUsed(answer.getTokensUsed())
                .timestamp(Instant.now())
                .build();
    }

    private UUID recordCapabilityInteraction(UUID studentId, Long courseId, UUID existingConvId,
                                            String defaultTitle, String query, String answer, String pageType) {
        try {
            AiConversation conv;
            if (existingConvId != null) {
                conv = conversationRepository.findByConversationUuid(existingConvId).orElse(null);
            } else {
                conv = null;
            }

            if (conv == null) {
                conv = AiConversation.builder()
                        .studentId(studentId)
                        .courseId(courseId)
                        .title(defaultTitle)
                        .status("ACTIVE")
                        .build();
                conv = conversationRepository.save(conv);
            }

            AiMessage userMsg = AiMessage.builder()
                    .conversation(conv)
                    .role("USER")
                    .content(query)
                    .pageType(pageType)
                    .build();
            messageRepository.save(userMsg);

            AiMessage asstMsg = AiMessage.builder()
                    .conversation(conv)
                    .role("ASSISTANT")
                    .content(answer)
                    .pageType(pageType)
                    .build();
            messageRepository.save(asstMsg);

            conv.setUpdatedAt(java.time.LocalDateTime.now());
            conversationRepository.save(conv);

            return conv.getConversationUuid();
        } catch (Exception e) {
            log.warn("Failed to persist capability conversation record: {}", e.getMessage());
            return UUID.randomUUID();
        }
    }
}

