package com.lms.aiservice.controller;

import com.lms.aiservice.dto.HealthResponse;
import com.lms.aiservice.dto.ReadyResponse;
import com.lms.aiservice.repository.AiConversationRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Health & Readiness", description = "Health and readiness probe endpoints for Asivo AI Service")
public class AiHealthController {

    private final AiConversationRepository conversationRepository;
    private final RestClient.Builder restClientBuilder;

    @Value("${course-service.url:http://localhost:8083}")
    private String courseServiceUrl;

    @Value("${user-service.url:http://localhost:8091}")
    private String userServiceUrl;

    @GetMapping("/health")
    @Operation(summary = "Liveness probe", description = "Returns UP when the AI service is alive. Never exposes internal credentials.")
    public ResponseEntity<HealthResponse> health() {
        return ResponseEntity.ok(HealthResponse.builder()
                .status("UP")
                .service("ai-service")
                .timestamp(Instant.now())
                .build());
    }

    @GetMapping("/ready")
    @Operation(summary = "Readiness probe", description = "Verifies internal database connectivity and downstream LMS readiness.")
    public ResponseEntity<ReadyResponse> ready() {
        String dbStatus = "CONNECTED";
        try {
            conversationRepository.count();
        } catch (Exception e) {
            log.warn("Readiness probe database check failed: {}", e.getMessage());
            dbStatus = "DISCONNECTED";
        }

        Map<String, String> downstream = new HashMap<>();
        downstream.put("course-service", checkDownstreamHealth(courseServiceUrl));
        downstream.put("user-service", checkDownstreamHealth(userServiceUrl));

        boolean isReady = "CONNECTED".equals(dbStatus);

        return ResponseEntity.ok(ReadyResponse.builder()
                .status(isReady ? "READY" : "NOT_READY")
                .service("ai-service")
                .database(dbStatus)
                .downstream(downstream)
                .timestamp(Instant.now())
                .build());
    }

    private String checkDownstreamHealth(String baseUrl) {
        try {
            RestClient client = restClientBuilder.baseUrl(baseUrl).build();
            Map<?, ?> resp = client.get().uri("/actuator/health").retrieve().body(Map.class);
            if (resp != null && "UP".equalsIgnoreCase(String.valueOf(resp.get("status")))) {
                return "UP";
            }
            return "REACHABLE";
        } catch (Exception e) {
            log.debug("Downstream health check notice for {}: {}", baseUrl, e.getMessage());
            return "DEGRADED";
        }
    }
}

