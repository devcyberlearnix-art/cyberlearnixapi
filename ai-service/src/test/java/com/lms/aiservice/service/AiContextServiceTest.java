package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsAssignmentClient;
import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.client.LmsProgressClient;
import com.lms.aiservice.client.LmsQuizClient;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.DownstreamProgress;
import com.lms.aiservice.dto.ResolveContextRequest;
import com.lms.aiservice.dto.ResolvedContextResponse;
import com.lms.aiservice.dto.StudentAiProfileResponse;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.repository.AiConversationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiContextServiceTest {

    @Mock
    private LmsCourseClient courseClient;

    @Mock
    private LmsProgressClient progressClient;

    @Mock
    private LmsQuizClient quizClient;

    @Mock
    private LmsAssignmentClient assignmentClient;

    @Mock
    private StudentAuthorizationService authorizationService;

    @Mock
    private AiConversationRepository conversationRepository;

    @Mock
    private AiAuditService auditService;

    private AiContextService contextService;

    private final UUID studentId = UUID.randomUUID();
    private final Long courseId = 21L;
    private final String bearerToken = "mock.jwt.token";

    @BeforeEach
    void setUp() {
        contextService = new AiContextService(
                courseClient, progressClient, quizClient, assignmentClient,
                authorizationService, conversationRepository, auditService
        );
    }

    @Test
    @DisplayName("Should successfully resolve context for enrolled student")
    void testResolveContextSuccess() {
        doNothing().when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        DownstreamCourse course = DownstreamCourse.builder()
                .id(courseId)
                .title("Modern Web Applications with React")
                .category("Web Development")
                .curriculum(new DownstreamCourse.Curriculum(courseId, List.of(
                        new DownstreamCourse.SectionDTO(1L, "Module 1", 1, List.of(
                                new DownstreamCourse.LectureDTO(101L, "Introduction to React", "Desc", 600, 1, true)
                        ))
                )))
                .materials(List.of(
                        new DownstreamCourse.Material(1L, "Course Slides", "PDF", "https://example.com/slides.pdf")
                ))
                .build();

        when(courseClient.getCourseDetails(courseId, bearerToken)).thenReturn(Optional.of(course));
        when(progressClient.getCourseProgress(courseId, studentId, bearerToken)).thenReturn(
                Optional.of(new DownstreamProgress.ProgressData(courseId, 45.0, 5, 10, 101L, "Introduction to React"))
        );

        ResolveContextRequest request = ResolveContextRequest.builder()
                .courseId(courseId)
                .lectureId(101L)
                .pageType("LECTURE_PAGE")
                .build();

        ResolvedContextResponse response = contextService.resolveContext(request, studentId, bearerToken);

        assertThat(response).isNotNull();
        assertThat(response.isAuthorized()).isTrue();
        assertThat(response.getStudentId()).isEqualTo(studentId);
        assertThat(response.getCourseId()).isEqualTo(courseId);
        assertThat(response.getCourseTitle()).isEqualTo("Modern Web Applications with React");
        assertThat(response.getLectureTitle()).isEqualTo("Introduction to React");
        assertThat(response.getCurrentProgress()).isEqualTo(45.0);
        assertThat(response.getApprovedKnowledgeSources()).isNotEmpty();
        assertThat(response.getApprovedKnowledgeSources()).contains("Lecture Content: Introduction to React");
    }

    @Test
    @DisplayName("Should reject context resolution if student is not enrolled")
    void testResolveContextNotEnrolled() {
        doThrow(new EnrollmentRequiredException("Active enrollment required"))
                .when(authorizationService).validateEnrollment(studentId, courseId, bearerToken);

        ResolveContextRequest request = ResolveContextRequest.builder()
                .courseId(courseId)
                .build();

        assertThatThrownBy(() -> contextService.resolveContext(request, studentId, bearerToken))
                .isInstanceOf(EnrollmentRequiredException.class)
                .hasMessageContaining("Active enrollment required");

        verify(courseClient, never()).getCourseDetails(any(), any());
    }

    @Test
    @DisplayName("Should retrieve student AI profile with enrolled courses summary")
    void testGetStudentAiProfile() {
        when(courseClient.getStudentEnrollments(studentId, bearerToken)).thenReturn(List.of(
                Map.of("courseId", 21L, "courseTitle", "Modern Web Applications with React", "category", "Web Development", "status", "ACTIVE")
        ));
        when(progressClient.getCourseProgress(21L, studentId, bearerToken)).thenReturn(
                Optional.of(new DownstreamProgress.ProgressData(21L, 80.0, 8, 10, null, null))
        );
        when(conversationRepository.findByStudentIdOrderByUpdatedAtDesc(studentId)).thenReturn(Collections.emptyList());

        StudentAiProfileResponse profile = contextService.getStudentAiProfile(studentId, bearerToken);

        assertThat(profile).isNotNull();
        assertThat(profile.getStudentId()).isEqualTo(studentId);
        assertThat(profile.getEnrolledCoursesCount()).isEqualTo(1);
        assertThat(profile.getEnrolledCourses().get(0).getTitle()).isEqualTo("Modern Web Applications with React");
        assertThat(profile.getEnrolledCourses().get(0).getProgressPercentage()).isEqualTo(80.0);
        assertThat(profile.getAiAccessStatus()).isEqualTo("AUTHORIZED");
    }
}

