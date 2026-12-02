package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.dto.*;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.entity.AiMessage;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.repository.AiConversationRepository;
import com.lms.aiservice.repository.AiMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiCapabilitiesServiceTest {

    @Mock
    private StudentAuthorizationService authorizationService;

    @Mock
    private VectorSearchService vectorSearchService;

    @Mock
    private AiModelGateway aiModelGateway;

    @Mock
    private LmsCourseClient courseClient;

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private AiMessageRepository messageRepository;

    private AiCapabilitiesService capabilitiesService;

    private final UUID studentId = UUID.randomUUID();
    private final Long courseId = 300L;
    private final String bearerToken = "mock.jwt.token";

    @BeforeEach
    void setUp() {
        capabilitiesService = new AiCapabilitiesService(
                authorizationService, vectorSearchService, aiModelGateway, courseClient,
                conversationRepository, messageRepository
        );
    }

    @Test
    @DisplayName("Should explain topic grounded in course material")
    void testExplainTopic() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        when(vectorSearchService.search(eq(courseId), any(), anyString(), anyInt(), anyDouble()))
                .thenReturn(List.of(RetrievedChunkDto.builder()
                        .sourceReference("Course #300 | OOP Section | Inheritance")
                        .content("Inheritance allows subclassing.")
                        .similarity(0.88)
                        .build()));

        when(aiModelGateway.generateGroundedResponse(eq(studentId), eq(courseId), anyString(), anyList(), eq("AI Learning Tutor"), anyString()))
                .thenReturn(GroundedAnswerDto.builder()
                        .answer("Inheritance is a fundamental OOP concept explained in the course.")
                        .isGrounded(true)
                        .sources(List.of("Course #300 | OOP Section | Inheritance"))
                        .tokensUsed(50)
                        .build());

        ExplainTopicRequest request = ExplainTopicRequest.builder()
                .courseId(courseId)
                .topic("Inheritance")
                .difficultyLevel("BEGINNER")
                .build();

        CapabilityResponse response = capabilitiesService.explainTopic(studentId, request, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getCapability()).isEqualTo("AI_LEARNING_TUTOR");
        assertThat(response.isGrounded()).isTrue();
        assertThat(response.getSources()).contains("Course #300 | OOP Section | Inheritance");
    }

    @Test
    @DisplayName("Should review student code and provide progressive hints")
    void testReviewCode() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        when(vectorSearchService.search(eq(courseId), any(), anyString(), anyInt(), anyDouble()))
                .thenReturn(List.of(RetrievedChunkDto.builder()
                        .sourceReference("Course #300 | Exception Handling")
                        .content("Always catch specific exceptions before generic Exception.")
                        .similarity(0.79)
                        .build()));

        when(aiModelGateway.generateGroundedResponse(eq(studentId), eq(courseId), anyString(), anyList(), eq("AI Coding Mentor"), anyString()))
                .thenReturn(GroundedAnswerDto.builder()
                        .answer("Check your try-catch hierarchy. Catch NullPointerException before Exception.")
                        .isGrounded(true)
                        .sources(List.of("Course #300 | Exception Handling"))
                        .tokensUsed(60)
                        .build());

        CodeReviewRequest request = CodeReviewRequest.builder()
                .courseId(courseId)
                .codeSnippet("try { obj.doWork(); } catch(Exception e) {}")
                .errorMessage("NullPointerException on line 1")
                .build();

        CapabilityResponse response = capabilitiesService.reviewCode(studentId, request, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getCapability()).isEqualTo("AI_CODING_MENTOR");
        assertThat(response.getContent()).contains("try-catch");
    }

    @Test
    @DisplayName("Should generate practice quiz from course checkpoints")
    void testGeneratePracticeQuiz() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        when(vectorSearchService.search(eq(courseId), any(), anyString(), anyInt(), anyDouble()))
                .thenReturn(List.of(RetrievedChunkDto.builder()
                        .sourceReference("Course #300 | Collections")
                        .content("List allows duplicates, Set requires unique elements.")
                        .similarity(0.82)
                        .build()));

        when(aiModelGateway.generateGroundedResponse(eq(studentId), eq(courseId), anyString(), anyList(), eq("AI Practice and Assessment Assistant"), anyString()))
                .thenReturn(GroundedAnswerDto.builder()
                        .answer("Question: Which collection interface disallows duplicates? Answer: Set.")
                        .isGrounded(true)
                        .sources(List.of("Course #300 | Collections"))
                        .tokensUsed(40)
                        .build());

        GeneratePracticeQuizRequest request = GeneratePracticeQuizRequest.builder()
                .courseId(courseId)
                .difficulty("INTERMEDIATE")
                .questionCount(3)
                .build();

        CapabilityResponse response = capabilitiesService.generatePracticeQuiz(studentId, request, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getCapability()).isEqualTo("AI_PRACTICE_ASSISTANT");
        assertThat(response.isGrounded()).isTrue();
    }

    @Test
    @DisplayName("Should deny capability access to unenrolled student")
    void testDenyUnenrolled() {
        doThrow(new EnrollmentRequiredException("Enrollment required"))
                .when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        ExplainTopicRequest request = ExplainTopicRequest.builder()
                .courseId(courseId)
                .topic("Polymorphism")
                .build();

        assertThatThrownBy(() -> capabilitiesService.explainTopic(studentId, request, bearerToken))
                .isInstanceOf(EnrollmentRequiredException.class);
    }
}

