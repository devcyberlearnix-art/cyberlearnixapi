package com.lms.aiservice.client;

import com.cyberlearnix.security.ServiceAuthUtil;
import com.lms.aiservice.dto.DownstreamUserProfile;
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
public class LmsUserClient {

    private final RestClient restClient;
    private final ServiceAuthUtil serviceAuthUtil;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public LmsUserClient(
            RestClient.Builder restClientBuilder,
            @Value("${user-service.url:http://localhost:8091}") String userServiceUrl,
            ServiceAuthUtil serviceAuthUtil,
            @Qualifier("userServiceCircuitBreaker") CircuitBreaker circuitBreaker,
            @Qualifier("userServiceRetry") Retry retry) {
        this.restClient = restClientBuilder
                .baseUrl(userServiceUrl)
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

    public Optional<DownstreamUserProfile.UserData> getUserProfile(UUID userId, String bearerToken) {
        Supplier<Optional<DownstreamUserProfile.UserData>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamUserProfile response = restClient.get()
                                .uri("/api/v1/users/{id}", userId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, userId)))
                                .retrieve()
                                .body(DownstreamUserProfile.class);

                        return response != null && response.getData() != null
                                ? Optional.of(response.getData())
                                : Optional.empty();
                    } catch (Exception e) {
                        log.debug("Failed to get user profile for userId: {}", userId);
                        return Optional.empty();
                    }
                }));

        return call.get();
    }
}

