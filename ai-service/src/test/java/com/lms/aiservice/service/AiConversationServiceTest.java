package com.lms.aiservice.service;

import com.lms.aiservice.dto.*;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.entity.AiMessage;
import com.lms.aiservice.exception.ConversationNotFoundException;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.repository.AiConversationRepository;
import com.lms.aiservice.repository.AiLearningMemoryRepository;
import com.lms.aiservice.repository.AiMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiConversationServiceTest {

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private AiMessageRepository messageRepository;

    @Mock
    private StudentAuthorizationService authorizationService;

    @Mock
    private AiAuditService auditService;

    @Mock
    private VectorSearchService vectorSearchService;

    @Mock
    private AiModelGateway aiModelGateway;

    @Mock
    private AiLearningMemoryRepository memoryRepository;

    private AiConversationService conversationService;

    private final UUID studentId = UUID.randomUUID();
    private final UUID conversationUuid = UUID.randomUUID();
    private final Long courseId = 21L;
    private final String bearerToken = "mock.jwt.token";

    @BeforeEach
    void setUp() {
        conversationService = new AiConversationService(
                conversationRepository, messageRepository, authorizationService, auditService,
                vectorSearchService, aiModelGateway, memoryRepository
        );
    }

    @Test
    @DisplayName("Should create conversation when student is enrolled")
    void testCreateConversationSuccess() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        AiConversation saved = AiConversation.builder()
                .id(1L)
                .conversationUuid(conversationUuid)
                .studentId(studentId)
                .courseId(courseId)
                .title("React Hooks Tutoring")
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(conversationRepository.save(any(AiConversation.class))).thenReturn(saved);

        CreateConversationRequest request = CreateConversationRequest.builder()
                .courseId(courseId)
                .title("React Hooks Tutoring")
                .build();

        ConversationResponse response = conversationService.createConversation(request, studentId, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getConversationId()).isEqualTo(conversationUuid);
        assertThat(response.getStudentId()).isEqualTo(studentId);
        assertThat(response.getCourseId()).isEqualTo(courseId);
        assertThat(response.getTitle()).isEqualTo("React Hooks Tutoring");
    }

    @Test
    @DisplayName("Should reject conversation creation if student is not enrolled")
    void testCreateConversationNotEnrolled() {
        doThrow(new EnrollmentRequiredException("Enrollment required"))
                .when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        CreateConversationRequest request = CreateConversationRequest.builder()
                .courseId(courseId)
                .title("Unauthorized Chat")
                .build();

        assertThatThrownBy(() -> conversationService.createConversation(request, studentId, bearerToken))
                .isInstanceOf(EnrollmentRequiredException.class);

        verify(conversationRepository, never()).save(any());
    }

    @Test
    @DisplayName("Should enforce ownership when retrieving conversation (IDOR defense)")
    void testGetConversationIdorDefense() {
        AiConversation otherStudentConversation = AiConversation.builder()
                .id(2L)
                .conversationUuid(conversationUuid)
                .studentId(UUID.randomUUID()) // different student!
                .courseId(courseId)
                .title("Private Notes")
                .status("ACTIVE")
                .build();

        when(conversationRepository.findByConversationUuid(conversationUuid)).thenReturn(Optional.of(otherStudentConversation));
        doThrow(new ConversationNotFoundException("Conversation not found"))
                .when(authorizationService).validateConversationOwnership(otherStudentConversation, studentId);

        assertThatThrownBy(() -> conversationService.getConversation(conversationUuid, studentId))
                .isInstanceOf(ConversationNotFoundException.class);
    }

    @Test
    @DisplayName("Should process chat message and return course-grounded answer")
    void testProcessChatMessageSuccess() {
        AiConversation conversation = AiConversation.builder()
                .id(1L)
                .conversationUuid(conversationUuid)
                .studentId(studentId)
                .courseId(courseId)
                .title("Tutoring Session")
                .status("ACTIVE")
                .build();

        when(conversationRepository.findByConversationUuid(conversationUuid)).thenReturn(Optional.of(conversation));
        doNothing().when(authorizationService).validateConversationOwnership(conversation, studentId);
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        when(vectorSearchService.search(eq(courseId), any(), anyString(), anyInt(), anyDouble()))
                .thenReturn(List.of(RetrievedChunkDto.builder()
                        .chunkUuid(UUID.randomUUID().toString())
                        .courseId(courseId)
                        .content("useState hook manages functional state")
                        .sourceReference("Course #21 | React Hooks")
                        .similarity(0.85)
                        .build()));

        when(memoryRepository.findByStudentIdAndCourseIdOrderByUpdatedAtDesc(studentId, courseId))
                .thenReturn(Collections.emptyList());

        when(aiModelGateway.generateGroundedResponse(eq(studentId), eq(courseId), anyString(), anyList(), anyString(), anyString()))
                .thenReturn(GroundedAnswerDto.builder()
                        .answer("useState is a React Hook that lets you add state to functional components.")
                        .isGrounded(true)
                        .sources(List.of("Course #21 | React Hooks"))
                        .tokensUsed(45)
                        .build());

        UUID messageUuid = UUID.randomUUID();
        AiMessage savedMessage = AiMessage.builder()
                .id(10L)
                .messageUuid(messageUuid)
                .conversation(conversation)
                .role("ASSISTANT")
                .content("useState is a React Hook that lets you add state to functional components.")
                .build();

        when(messageRepository.save(any(AiMessage.class))).thenReturn(savedMessage);

        AiChatMessageRequest request = AiChatMessageRequest.builder()
                .conversationId(conversationUuid)
                .message("Can you explain useState?")
                .build();

        AiChatMessageResponse response = conversationService.processChatMessage(request, studentId, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getConversationId()).isEqualTo(conversationUuid);
        assertThat(response.getRole()).isEqualTo("ASSISTANT");
        assertThat(response.getStatus()).isEqualTo("SUCCESS");
        assertThat(response.isGrounded()).isTrue();
        assertThat(response.getContent()).contains("useState");
        assertThat(response.getSources()).contains("Course #21 | React Hooks");
    }
}
