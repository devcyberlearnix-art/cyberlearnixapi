package com.lms.aiservice.client;

import com.cyberlearnix.security.ServiceAuthUtil;
import com.lms.aiservice.dto.DownstreamAssignment;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Component
@Slf4j
public class LmsAssignmentClient {

    private final RestClient restClient;
    private final ServiceAuthUtil serviceAuthUtil;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public LmsAssignmentClient(
            RestClient.Builder restClientBuilder,
            @Value("${course-service.url:http://localhost:8083}") String courseServiceUrl,
            ServiceAuthUtil serviceAuthUtil,
            @Qualifier("courseServiceCircuitBreaker") CircuitBreaker circuitBreaker,
            @Qualifier("courseServiceRetry") Retry retry) {
        this.restClient = restClientBuilder
                .baseUrl(courseServiceUrl)
                .build();
        this.serviceAuthUtil = serviceAuthUtil;
        this.circuitBreaker = circuitBreaker;
        this.retry = retry;
    }

    private HttpHeaders createHeaders(String bearerToken, UUID studentId) {
        HttpHeaders headers = new HttpHeaders();
        try {
            headers.set(serviceAuthUtil.getAuthHeaderName(), serviceAuthUtil.generateServiceToken());
        } catch (Exception ignored) {}
        if (bearerToken != null && !bearerToken.isBlank()) {
            headers.set(HttpHeaders.AUTHORIZATION, bearerToken.startsWith("Bearer ") ? bearerToken : "Bearer " + bearerToken);
        }
        if (studentId != null) {
            headers.set("X-User-Id", studentId.toString());
            headers.set("X-User-Role", "ROLE_STUDENT");
        }
        return headers;
    }

    public Optional<DownstreamAssignment.AssignmentData> getAssignment(Long assignmentId, UUID studentId, String bearerToken) {
        Supplier<Optional<DownstreamAssignment.AssignmentData>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamAssignment response = restClient.get()
                                .uri("/api/v1/assignments/{assignmentId}", assignmentId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, studentId)))
                                .retrieve()
                                .body(DownstreamAssignment.class);

                        return response != null && response.getData() != null
                                ? Optional.of(response.getData())
                                : Optional.empty();
                    } catch (Exception e) {
                        log.debug("Failed to get assignment for assignmentId: {}", assignmentId);
                        return Optional.empty();
                    }
                }));

        return call.get();
    }
}

