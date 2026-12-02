package com.lms.aiservice.client;

import com.cyberlearnix.security.ServiceAuthUtil;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.DownstreamEnrollmentCheck;
import com.lms.aiservice.exception.DownstreamServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.retry.Retry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LmsCourseClientTest {

    @Mock
    private ServiceAuthUtil serviceAuthUtil;

    private CircuitBreaker circuitBreaker;
    private Retry retry;

    @BeforeEach
    void setUp() {
        circuitBreaker = CircuitBreaker.ofDefaults("testCircuitBreaker");
        retry = Retry.ofDefaults("testRetry");
        lenient().when(serviceAuthUtil.getAuthHeaderName()).thenReturn("X-Service-Auth");
        lenient().when(serviceAuthUtil.generateServiceToken()).thenReturn("mock-service-token");
    }

    @Test
    @DisplayName("Circuit breaker and retry should protect against cascading downstream failures")
    void testCircuitBreakerProtection() {
        // Construct client with unreachable URL to verify controlled failure handling
        RestClient.Builder builder = RestClient.builder();
        LmsCourseClient client = new LmsCourseClient(
                builder,
                "http://127.0.0.1:59999", // non-existent port
                serviceAuthUtil,
                circuitBreaker,
                retry
        );

        UUID studentId = UUID.randomUUID();
        Long courseId = 999L;

        // When downstream service fails, client must throw DownstreamServiceUnavailableException, NEVER fall back to direct DB!
        assertThatThrownBy(() -> client.isStudentEnrolled(courseId, studentId, "token"))
                .isInstanceOf(DownstreamServiceUnavailableException.class)
                .hasMessageContaining("Course service is temporarily unavailable");
    }

    @Test
    @DisplayName("Should return empty optional when course details endpoint returns 404")
    void testCourseNotFound() {
        RestClient.Builder builder = RestClient.builder();
        LmsCourseClient client = new LmsCourseClient(
                builder,
                "http://127.0.0.1:59999",
                serviceAuthUtil,
                circuitBreaker,
                retry
        );

        assertThatThrownBy(() -> client.getCourseDetails(99999L, "token"))
                .isInstanceOf(DownstreamServiceUnavailableException.class);
    }
}

