package com.lms.aiservice.client;

import com.cyberlearnix.security.ServiceAuthUtil;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.DownstreamEnrollmentCheck;
import com.lms.aiservice.exception.DownstreamServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

@Component
@Slf4j
public class LmsCourseClient {

    private final RestClient restClient;
    private final ServiceAuthUtil serviceAuthUtil;
    private final CircuitBreaker circuitBreaker;
    private final Retry retry;

    public LmsCourseClient(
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
        } catch (Exception e) {
            log.debug("ServiceAuthUtil generation notice: {}", e.getMessage());
        }
        if (bearerToken != null && !bearerToken.isBlank()) {
            headers.set(HttpHeaders.AUTHORIZATION, bearerToken.startsWith("Bearer ") ? bearerToken : "Bearer " + bearerToken);
        }
        if (studentId != null) {
            headers.set("X-User-Id", studentId.toString());
            headers.set("X-User-Role", "ROLE_STUDENT");
        }
        return headers;
    }

    public boolean isStudentEnrolled(Long courseId, UUID studentId, String bearerToken) {
        Supplier<Boolean> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamEnrollmentCheck response = restClient.get()
                                .uri("/api/v1/enrollments/check/{courseId}", courseId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, studentId)))
                                .retrieve()
                                .onStatus(HttpStatusCode::is4xxClientError, (req, resp) -> {
                                    log.debug("Enrollment check returned 4xx status: {}", resp.getStatusCode());
                                })
                                .body(DownstreamEnrollmentCheck.class);

                        return response != null && response.getData() != null && response.getData().isEnrolled();
                    } catch (RestClientResponseException e) {
                        if (e.getStatusCode().value() == 404 || e.getStatusCode().value() == 403) {
                            return false;
                        }
                        log.warn("Downstream enrollment check returned status: {}", e.getStatusCode());
                        return false;
                    } catch (Exception e) {
                        log.error("Failed to check enrollment for courseId: {}, studentId: {}", courseId, studentId, e);
                        throw new DownstreamServiceUnavailableException("Course service is temporarily unavailable for enrollment verification", e);
                    }
                }));

        return call.get();
    }

    public Optional<DownstreamCourse> getCourseDetails(Long courseId, String bearerToken) {
        Supplier<Optional<DownstreamCourse>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        DownstreamCourse course = restClient.get()
                                .uri("/api/v1/courses/{courseId}", courseId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, null)))
                                .retrieve()
                                .body(DownstreamCourse.class);
                        return Optional.ofNullable(course);
                    } catch (RestClientResponseException e) {
                        if (e.getStatusCode().value() == 404) {
                            return Optional.empty();
                        }
                        log.warn("Course service getCourse returned status: {}", e.getStatusCode());
                        return Optional.empty();
                    } catch (Exception e) {
                        log.error("Failed to retrieve course details for courseId: {}", courseId, e);
                        throw new DownstreamServiceUnavailableException("Course service is temporarily unavailable for course details", e);
                    }
                }));

        return call.get();
    }

    public List<Map<String, Object>> getStudentEnrollments(UUID studentId, String bearerToken) {
        Supplier<List<Map<String, Object>>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        List<Map<String, Object>> enrollments = restClient.get()
                                .uri("/api/v1/enrollments/users/{studentId}", studentId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, studentId)))
                                .retrieve()
                                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
                        return enrollments != null ? enrollments : Collections.emptyList();
                    } catch (Exception e) {
                        log.error("Failed to retrieve student enrollments for studentId: {}", studentId, e);
                        return Collections.emptyList();
                    }
                }));

        return call.get();
    }

    public List<Map<String, Object>> getCourseSections(Long courseId, String bearerToken) {
        Supplier<List<Map<String, Object>>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        List<Map<String, Object>> sections = restClient.get()
                                .uri("/api/v1/courses/{courseId}/sections", courseId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, null)))
                                .retrieve()
                                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
                        return sections != null ? sections : Collections.emptyList();
                    } catch (Exception e) {
                        log.warn("Failed to get sections for course {}: {}", courseId, e.getMessage());
                        return Collections.emptyList();
                    }
                }));

        return call.get();
    }

    public List<Map<String, Object>> getSectionLectures(Long sectionId, String bearerToken) {
        Supplier<List<Map<String, Object>>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        List<Map<String, Object>> lectures = restClient.get()
                                .uri("/api/v1/sections/{sectionId}/lectures", sectionId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, null)))
                                .retrieve()
                                .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {});
                        return lectures != null ? lectures : Collections.emptyList();
                    } catch (Exception e) {
                        log.warn("Failed to get lectures for section {}: {}", sectionId, e.getMessage());
                        return Collections.emptyList();
                    }
                }));

        return call.get();
    }

    public Optional<Map<String, Object>> getLectureDetails(Long lectureId, String bearerToken) {
        Supplier<Optional<Map<String, Object>>> call = CircuitBreaker.decorateSupplier(circuitBreaker,
                Retry.decorateSupplier(retry, () -> {
                    try {
                        Map<String, Object> lecture = restClient.get()
                                .uri("/api/v1/sections/lectures/{lectureId}", lectureId)
                                .headers(h -> h.addAll(createHeaders(bearerToken, null)))
                                .retrieve()
                                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
                        return Optional.ofNullable(lecture);
                    } catch (Exception e) {
                        log.warn("Failed to get lecture details for {}: {}", lectureId, e.getMessage());
                        return Optional.empty();
                    }
                }));

        return call.get();
    }
}

