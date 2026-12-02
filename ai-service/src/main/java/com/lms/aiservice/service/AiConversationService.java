package com.lms.aiservice.service;

import com.lms.aiservice.dto.AiChatMessageRequest;
import com.lms.aiservice.dto.AiChatMessageResponse;
import com.lms.aiservice.dto.ConversationDetailResponse;
import com.lms.aiservice.dto.ConversationResponse;
import com.lms.aiservice.dto.CreateConversationRequest;
import com.lms.aiservice.dto.MessageDTO;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.entity.AiMessage;
import com.lms.aiservice.exception.ConversationNotFoundException;
import com.lms.aiservice.repository.AiConversationRepository;
import com.lms.aiservice.repository.AiMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiConversationService {

    private final AiConversationRepository conversationRepository;
    private final AiMessageRepository messageRepository;
    private final StudentAuthorizationService authorizationService;
    private final AiAuditService auditService;
    private final VectorSearchService vectorSearchService;
    private final AiModelGateway aiModelGateway;
    private final com.lms.aiservice.repository.AiLearningMemoryRepository memoryRepository;

    @Transactional
    public ConversationResponse createConversation(CreateConversationRequest request, UUID studentId, String bearerToken) {
        // Enforce course enrollment prior to creating learning conversation
        authorizationService.validateEnrollment(studentId, request.getCourseId(), bearerToken);

        AiConversation conversation = AiConversation.builder()
                .studentId(studentId)
                .courseId(request.getCourseId())
                .title(request.getTitle())
                .status("ACTIVE")
                .build();

        AiConversation saved = conversationRepository.save(conversation);

        auditService.logEvent(studentId, "CREATE_CONVERSATION", "CONVERSATION",
                saved.getConversationUuid().toString(), "SUCCESS", "Created conversation for course " + request.getCourseId(), null);

        return toConversationResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ConversationResponse> getStudentConversations(UUID studentId) {
        List<AiConversation> conversations = conversationRepository.findByStudentIdOrderByUpdatedAtDesc(studentId);
        return conversations.stream()
                .map(this::toConversationResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ConversationDetailResponse getConversation(UUID conversationUuid, UUID studentId) {
        AiConversation conversation = conversationRepository.findByConversationUuid(conversationUuid)
                .orElseThrow(() -> new ConversationNotFoundException("Conversation not found: " + conversationUuid));

        // Enforce ownership check (IDOR defense)
        authorizationService.validateConversationOwnership(conversation, studentId);

        List<AiMessage> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(conversation.getId());
        List<MessageDTO> messageDTOs = messages.stream()
                .map(m -> MessageDTO.builder()
                        .messageId(m.getMessageUuid())
                        .role(m.getRole())
                        .content(m.getContent())
                        .pageType(m.getPageType())
                        .lectureId(m.getLectureId())
                        .quizId(m.getQuizId())
                        .assignmentId(m.getAssignmentId())
                        .createdAt(m.getCreatedAt())
                        .build())
                .toList();

        return ConversationDetailResponse.builder()
                .conversationId(conversation.getConversationUuid())
                .studentId(conversation.getStudentId())
                .courseId(conversation.getCourseId())
                .title(conversation.getTitle())
                .status(conversation.getStatus())
                .createdAt(conversation.getCreatedAt())
                .updatedAt(conversation.getUpdatedAt())
                .messages(messageDTOs)
                .build();
    }

    @Transactional
    public void deleteConversation(UUID conversationUuid, UUID studentId) {
        AiConversation conversation = conversationRepository.findByConversationUuid(conversationUuid)
                .orElseThrow(() -> new ConversationNotFoundException("Conversation not found: " + conversationUuid));

        // Enforce ownership check
        authorizationService.validateConversationOwnership(conversation, studentId);

        conversationRepository.delete(conversation);

        auditService.logEvent(studentId, "DELETE_CONVERSATION", "CONVERSATION",
                conversationUuid.toString(), "SUCCESS", "Deleted conversation", null);
    }

    @Transactional
    public AiChatMessageResponse processChatMessage(AiChatMessageRequest request, UUID studentId, String bearerToken) {
        AiConversation conversation = conversationRepository.findByConversationUuid(request.getConversationId())
                .orElseThrow(() -> new ConversationNotFoundException("Conversation not found: " + request.getConversationId()));

        // Enforce ownership check (IDOR prevention)
        authorizationService.validateConversationOwnership(conversation, studentId);

        // Enforce course enrollment check
        authorizationService.validateEnrollment(studentId, conversation.getCourseId(), bearerToken);

        // 1. Persist student message
        AiMessage userMessage = AiMessage.builder()
                .conversation(conversation)
                .role("USER")
                .content(request.getMessage())
                .pageType(request.getPageType())
                .lectureId(request.getLectureId())
                .quizId(request.getQuizId())
                .assignmentId(request.getAssignmentId())
                .build();
        messageRepository.save(userMessage);

        // 2. Retrieve relevant course chunks from vector database
        List<com.lms.aiservice.dto.RetrievedChunkDto> chunks = vectorSearchService.search(
                conversation.getCourseId(),
                request.getLectureId(),
                request.getMessage(),
                VectorSearchService.DEFAULT_TOP_K,
                VectorSearchService.DEFAULT_SIMILARITY_THRESHOLD
        );

        // 3. Retrieve student learning context
        List<com.lms.aiservice.entity.AiLearningMemory> memories =
                memoryRepository.findByStudentIdAndCourseIdOrderByUpdatedAtDesc(studentId, conversation.getCourseId());
        StringBuilder memorySummary = new StringBuilder();
        if (!memories.isEmpty()) {
            memorySummary.append("Student verified learning difficulties / checkpoints:\n");
            for (com.lms.aiservice.entity.AiLearningMemory m : memories) {
                memorySummary.append("- ").append(m.getTopic()).append(": ").append(m.getDetail()).append("\n");
            }
        }

        // 4. Generate course-grounded response through AI Model Gateway
        String capabilityRole = request.getPageType() != null && request.getPageType().contains("LECTURE")
                ? "AI Course and Lecture Assistant"
                : (request.getPageType() != null && request.getPageType().contains("QUIZ")
                ? "AI Practice and Assessment Assistant"
                : "AI Learning Tutor");

        com.lms.aiservice.dto.GroundedAnswerDto groundedResult = aiModelGateway.generateGroundedResponse(
                studentId,
                conversation.getCourseId(),
                request.getMessage(),
                chunks,
                capabilityRole,
                memorySummary.toString()
        );

        // 5. Persist assistant response
        AiMessage assistantMessage = AiMessage.builder()
                .conversation(conversation)
                .role("ASSISTANT")
                .content(groundedResult.getAnswer())
                .pageType(request.getPageType())
                .lectureId(request.getLectureId())
                .quizId(request.getQuizId())
                .assignmentId(request.getAssignmentId())
                .build();
        AiMessage savedAssistantMessage = messageRepository.save(assistantMessage);

        // 6. Update conversation timestamp
        conversation.setUpdatedAt(java.time.LocalDateTime.now());
        conversationRepository.save(conversation);

        // 7. Audit log event
        auditService.logEvent(studentId, "CHAT_COMPLETION", "MESSAGE",
                savedAssistantMessage.getMessageUuid().toString(), "SUCCESS",
                "Generated grounded response with " + groundedResult.getSources().size() + " sources", null);

        return AiChatMessageResponse.builder()
                .messageId(savedAssistantMessage.getMessageUuid())
                .conversationId(conversation.getConversationUuid())
                .role("ASSISTANT")
                .content(groundedResult.getAnswer())
                .status("SUCCESS")
                .phase("PRODUCTION_READY")
                .contextEnforced(true)
                .grounded(groundedResult.isGrounded())
                .sources(groundedResult.getSources())
                .tokensUsed(groundedResult.getTokensUsed())
                .approvedSourcePolicy("COURSE_ONLY_KNOWLEDGE_RESTRICTED")
                .acknowledgement("Response strictly grounded in authorized Asivo course content.")
                .timestamp(Instant.now())
                .build();
    }

    private ConversationResponse toConversationResponse(AiConversation conv) {
        int messageCount = conv.getMessages() != null ? conv.getMessages().size() : 0;
        return ConversationResponse.builder()
                .conversationId(conv.getConversationUuid())
                .studentId(conv.getStudentId())
                .courseId(conv.getCourseId())
                .title(conv.getTitle())
                .status(conv.getStatus())
                .messageCount(messageCount)
                .createdAt(conv.getCreatedAt())
                .updatedAt(conv.getUpdatedAt())
                .build();
    }
}

