package com.lms.aiservice.controller;

import com.cyberlearnix.security.SharedJwtValidator;
import com.lms.aiservice.dto.HealthResponse;
import com.lms.aiservice.dto.ReadyResponse;
import com.lms.aiservice.repository.AiConversationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AiHealthControllerTest {

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private RestClient.Builder restClientBuilder;

    private AiHealthController healthController;

    @BeforeEach
    void setUp() {
        healthController = new AiHealthController(conversationRepository, restClientBuilder);
    }

    @Test
    @DisplayName("Health endpoint should return UP and service name without exposing credentials")
    void testHealthEndpoint() {
        ResponseEntity<HealthResponse> response = healthController.health();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("UP");
        assertThat(response.getBody().getService()).isEqualTo("ai-service");
        assertThat(response.getBody().getTimestamp()).isNotNull();
    }

    @Test
    @DisplayName("Ready endpoint should return READY when database is accessible")
    void testReadyEndpointDatabaseConnected() {
        when(conversationRepository.count()).thenReturn(5L);

        ResponseEntity<ReadyResponse> response = healthController.ready();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("READY");
        assertThat(response.getBody().getDatabase()).isEqualTo("CONNECTED");
    }

    @Test
    @DisplayName("Ready endpoint should return NOT_READY when database is disconnected")
    void testReadyEndpointDatabaseDisconnected() {
        when(conversationRepository.count()).thenThrow(new RuntimeException("DB Connection refused"));

        ResponseEntity<ReadyResponse> response = healthController.ready();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo("NOT_READY");
        assertThat(response.getBody().getDatabase()).isEqualTo("DISCONNECTED");
    }
}

