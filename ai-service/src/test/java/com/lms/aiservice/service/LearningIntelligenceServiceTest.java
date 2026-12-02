package com.lms.aiservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.client.LmsProgressClient;
import com.lms.aiservice.dto.CreateStudyPlanRequest;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.DownstreamProgress;
import com.lms.aiservice.dto.LearningSummaryResponse;
import com.lms.aiservice.dto.StudyPlanResponse;
import com.lms.aiservice.dto.WeakTopicDto;
import com.lms.aiservice.entity.AiLearningMemory;
import com.lms.aiservice.entity.AiStudyPlan;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.repository.AiLearningMemoryRepository;
import com.lms.aiservice.repository.AiStudyPlanRepository;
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
class LearningIntelligenceServiceTest {

    @Mock
    private LmsCourseClient courseClient;

    @Mock
    private LmsProgressClient progressClient;

    @Mock
    private StudentAuthorizationService authorizationService;

    @Mock
    private AiLearningMemoryRepository memoryRepository;

    @Mock
    private AiStudyPlanRepository studyPlanRepository;

    private LearningIntelligenceService learningService;

    private final UUID studentId = UUID.randomUUID();
    private final Long courseId = 300L;
    private final String bearerToken = "mock.jwt.token";

    @BeforeEach
    void setUp() {
        learningService = new LearningIntelligenceService(
                courseClient, progressClient, authorizationService, memoryRepository, studyPlanRepository, new ObjectMapper()
        );
    }

    @Test
    @DisplayName("Should generate learning summary with progress, weak topics, and recommendations")
    void testGetLearningSummarySuccess() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        DownstreamCourse course = DownstreamCourse.builder()
                .id(courseId)
                .title("Java Programming Foundations")
                .build();
        when(courseClient.getCourseDetails(courseId, bearerToken)).thenReturn(Optional.of(course));

        DownstreamProgress.ProgressData progress = DownstreamProgress.ProgressData.builder()
                .courseId(courseId)
                .progressPercentage(45.0)
                .completedLectures(18)
                .totalLectures(40)
                .build();
        when(progressClient.getCourseProgress(courseId, studentId, bearerToken)).thenReturn(Optional.of(progress));

        AiLearningMemory weakMem = AiLearningMemory.builder()
                .studentId(studentId)
                .courseId(courseId)
                .memoryType("WEAK_TOPIC")
                .topic("Recursion")
                .detail("Confusion regarding base cases and stack overflow")
                .confidenceScore(0.9)
                .build();
        when(memoryRepository.findByStudentIdAndCourseIdOrderByUpdatedAtDesc(studentId, courseId))
                .thenReturn(List.of(weakMem));

        LearningSummaryResponse summary = learningService.getLearningSummary(studentId, courseId, bearerToken);

        assertThat(summary).isNotNull();
        assertThat(summary.getCourseId()).isEqualTo(courseId);
        assertThat(summary.getProgressPercentage()).isEqualTo(45.0);
        assertThat(summary.getCompletedLectures()).isEqualTo(18);
        assertThat(summary.getTotalLectures()).isEqualTo(40);
        assertThat(summary.getWeakTopics()).hasSize(1);
        assertThat(summary.getWeakTopics().get(0).getTopic()).isEqualTo("Recursion");
        assertThat(summary.getRecommendations()).isNotEmpty();
    }

    @Test
    @DisplayName("Should reject learning summary for unenrolled student")
    void testGetLearningSummaryUnenrolled() {
        doThrow(new EnrollmentRequiredException("Enrollment required"))
                .when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        assertThatThrownBy(() -> learningService.getLearningSummary(studentId, courseId, bearerToken))
                .isInstanceOf(EnrollmentRequiredException.class);
    }

    @Test
    @DisplayName("Should create realistic milestone-based study plan")
    void testCreateStudyPlan() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        DownstreamCourse course = DownstreamCourse.builder()
                .id(courseId)
                .title("Java Programming Foundations")
                .build();
        when(courseClient.getCourseDetails(courseId, bearerToken)).thenReturn(Optional.of(course));

        AiStudyPlan saved = AiStudyPlan.builder()
                .id(1L)
                .planUuid(UUID.randomUUID())
                .studentId(studentId)
                .courseId(courseId)
                .title("30-Day Structured Roadmap")
                .goalDescription("Master Java in 30 days")
                .targetDays(30)
                .dailyMinutes(60)
                .status("ACTIVE")
                .createdAt(LocalDateTime.now())
                .build();
        when(studyPlanRepository.save(any(AiStudyPlan.class))).thenReturn(saved);

        CreateStudyPlanRequest req = CreateStudyPlanRequest.builder()
                .courseId(courseId)
                .goalDescription("Master Java in 30 days")
                .targetDays(30)
                .dailyMinutes(60)
                .build();

        StudyPlanResponse response = learningService.createStudyPlan(studentId, req, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.getTargetDays()).isEqualTo(30);
        assertThat(response.getDailyMinutes()).isEqualTo(60);
        assertThat(response.getMilestones()).hasSize(5);
        verify(studyPlanRepository).save(any(AiStudyPlan.class));
    }
}

