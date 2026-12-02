package com.lms.aiservice.security;

import com.cyberlearnix.security.SharedJwtValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.aiservice.controller.AiChatController;
import com.lms.aiservice.controller.AiContextController;
import com.lms.aiservice.controller.AiConversationController;
import com.lms.aiservice.controller.AiHealthController;
import com.lms.aiservice.dto.AiChatMessageRequest;
import com.lms.aiservice.dto.CreateConversationRequest;
import com.lms.aiservice.dto.ResolveContextRequest;
import com.lms.aiservice.exception.AiGlobalExceptionHandler;
import com.lms.aiservice.exception.ConversationNotFoundException;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.service.AiAuditService;
import com.lms.aiservice.service.AiContextService;
import com.lms.aiservice.service.AiConversationService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AiSecurityIntegrationTest {

    private static final String SECRET = "8c4e9d2f1a7b6c5d9e3f0a1b7c8d4e5f9a2b6c1d8e7f3a4b5c9d1e6f8a2b7c3";
    private static final String ISSUER = "cyberlearnix";
    private static final String AUDIENCE = "cyberlearnix-clients";

    private MockMvc mockMvc;
    private SharedJwtValidator jwtValidator;
    private ObjectMapper objectMapper;

    @Mock
    private AiContextService contextService;

    @Mock
    private AiConversationService conversationService;

    private StudentIdentityResolver identityResolver;

    private final UUID studentA = UUID.randomUUID();
    private final UUID studentB = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
        jwtValidator = new SharedJwtValidator(SECRET, ISSUER, AUDIENCE);
        identityResolver = new StudentIdentityResolver();
        objectMapper = new ObjectMapper();

        JwtTokenFilter jwtTokenFilter = new JwtTokenFilter(jwtValidator);

        AiContextController contextController = new AiContextController(contextService, identityResolver);
        AiConversationController conversationController = new AiConversationController(conversationService, identityResolver);
        AiChatController chatController = new AiChatController(conversationService, identityResolver);

        mockMvc = MockMvcBuilders.standaloneSetup(contextController, conversationController, chatController)
                .addFilters(jwtTokenFilter)
                .setControllerAdvice(new AiGlobalExceptionHandler())
                .build();
    }

    @org.junit.jupiter.api.AfterEach
    void tearDown() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    private String createValidToken(UUID userId, String role) {
        return jwtValidator.generateToken(userId.toString(), role);
    }

    private String createExpiredToken(UUID userId, String role) {
        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        return Jwts.builder()
                .subject(userId.toString())
                .claim("role", role)
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .issuedAt(new Date(System.currentTimeMillis() - 3600000L))
                .expiration(new Date(System.currentTimeMillis() - 1000L))
                .signWith(key)
                .compact();
    }

    @Test
    @DisplayName("Security 1: Request without JWT must be rejected (Unauthorized)")
    void testRequestWithoutJwt() throws Exception {
        // Without Authorization header, security context remains empty
        mockMvc.perform(get("/api/v1/ai/context"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Security 2: Request with malformed JWT must be rejected")
    void testRequestWithMalformedJwt() throws Exception {
        mockMvc.perform(get("/api/v1/ai/context")
                        .header("Authorization", "Bearer invalid.malformed.token"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Security 3: Request with expired JWT must be rejected")
    void testRequestWithExpiredJwt() throws Exception {
        String expiredToken = createExpiredToken(studentA, "STUDENT");

        mockMvc.perform(get("/api/v1/ai/context")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Security 4: Request with forged identity header (X-User-Id) must not override token identity")
    void testForgedIdentityHeaderIgnored() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        // Attacker attempts to spoof studentB via X-User-Id header
        mockMvc.perform(get("/api/v1/ai/context")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .header("X-User-Id", studentB.toString()))
                .andExpect(status().isOk());

        // Verify that context service was called with studentA from JWT, NOT the forged studentB header!
        verify(contextService).getStudentAiProfile(eq(studentA), any());
        verify(contextService, never()).getStudentAiProfile(eq(studentB), any());
    }

    @Test
    @DisplayName("Security 5: Student identity is server-derived, student cannot access another student's context")
    void testServerDerivedIdentityIsolation() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        mockMvc.perform(get("/api/v1/ai/context")
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isOk());

        verify(contextService).getStudentAiProfile(eq(studentA), any());
    }

    @Test
    @DisplayName("Security 6: Student accessing un-enrolled course returns 403 ENROLLMENT_REQUIRED")
    void testAccessUnEnrolledCourseRejected() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        ResolveContextRequest request = ResolveContextRequest.builder()
                .courseId(999L)
                .pageType("COURSE_PAGE")
                .build();

        when(contextService.resolveContext(any(), eq(studentA), any()))
                .thenThrow(new EnrollmentRequiredException("Student is not enrolled in course 999"));

        mockMvc.perform(post("/api/v1/ai/context/resolve")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("ENROLLMENT_REQUIRED"))
                .andExpect(jsonPath("$.message").value("Student is not enrolled in course 999"));
    }

    @Test
    @DisplayName("Security 7: Student accessing another student's conversation returns 404 NOT_FOUND (IDOR protection)")
    void testAccessOtherStudentConversationRejected() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");
        UUID otherStudentConversationId = UUID.randomUUID();

        when(conversationService.getConversation(eq(otherStudentConversationId), eq(studentA)))
                .thenThrow(new ConversationNotFoundException("Conversation not found: " + otherStudentConversationId));

        mockMvc.perform(get("/api/v1/ai/conversations/{conversationId}", otherStudentConversationId)
                        .header("Authorization", "Bearer " + tokenStudentA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("Security 8: Invalid or missing course ID in context resolution returns 400 Bad Request")
    void testInvalidCourseIdRejected() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        // Missing courseId (courseId is @NotNull)
        String body = "{\"pageType\":\"COURSE_PAGE\"}";

        mockMvc.perform(post("/api/v1/ai/context/resolve")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("Security 9: Empty message content in chat returns 400 Bad Request")
    void testEmptyChatMessageRejected() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        AiChatMessageRequest chatRequest = AiChatMessageRequest.builder()
                .conversationId(UUID.randomUUID())
                .message("") // Blank message
                .build();

        mockMvc.perform(post("/api/v1/ai/chat")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    @DisplayName("Security 10: Message exceeding maximum length (2000 chars) returns 400 Bad Request")
    void testOversizedChatMessageRejected() throws Exception {
        String tokenStudentA = createValidToken(studentA, "STUDENT");

        String longMessage = "a".repeat(2001);
        AiChatMessageRequest chatRequest = AiChatMessageRequest.builder()
                .conversationId(UUID.randomUUID())
                .message(longMessage)
                .build();

        mockMvc.perform(post("/api/v1/ai/chat")
                        .header("Authorization", "Bearer " + tokenStudentA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(chatRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }
}
