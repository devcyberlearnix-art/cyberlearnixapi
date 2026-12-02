package com.lms.aiservice.client;

import com.cyberlearnix.security.ServiceAuthUtil;
import com.lms.aiservice.dto.DownstreamProgress;
import com.lms.aiservice.exception.DownstreamServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Component
@Slf4j
public class LmsProgressClient {

    private final RestClient restClient;
    private final ServiceAuthUtil serviceAuthUtil;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public LmsProgressClient(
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

    public Optional<DownstreamProgress.ProgressData> getCourseProgress(Long courseId, UUID studentId, String bearerToken) {
        Supplier<Optional<DownstreamProgress.ProgressData>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamProgress response = restClient.get()
                                .uri("/api/v1/progress/courses/{courseId}", courseId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, studentId)))
                                .retrieve()
                                .body(DownstreamProgress.class);

                        return response != null && response.getData() != null
                                ? Optional.of(response.getData())
                                : Optional.empty();
                    } catch (RestClientResponseException e) {
                        log.debug("Progress retrieval returned status: {}", e.getStatusCode());
                        return Optional.empty();
                    } catch (Exception e) {
                        log.warn("Failed to get course progress for courseId: {}, studentId: {}", courseId, studentId, e);
                        return Optional.empty();
                    }
                }));

        return call.get();
    }

    public Optional<DownstreamProgress.LectureProgressData> getLectureProgress(Long lectureId, UUID studentId, String bearerToken) {
        Supplier<Optional<DownstreamProgress.LectureProgressData>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamProgress.LectureProgressData response = restClient.get()
                                .uri("/api/v1/progress/lectures/{lectureId}", lectureId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, studentId)))
                                .retrieve()
                                .body(DownstreamProgress.LectureProgressData.class);

                        return Optional.ofNullable(response);
                    } catch (Exception e) {
                        log.debug("Failed to get lecture progress for lectureId: {}, studentId: {}", lectureId, studentId);
                        return Optional.empty();
                    }
                }));

        return call.get();
    }
}

