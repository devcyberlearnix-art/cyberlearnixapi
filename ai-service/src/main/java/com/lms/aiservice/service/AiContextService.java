package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.client.LmsProgressClient;
import com.lms.aiservice.client.LmsQuizClient;
import com.lms.aiservice.client.LmsAssignmentClient;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.DownstreamProgress;
import com.lms.aiservice.dto.DownstreamQuiz;
import com.lms.aiservice.dto.DownstreamAssignment;
import com.lms.aiservice.dto.ResolveContextRequest;
import com.lms.aiservice.dto.ResolvedContextResponse;
import com.lms.aiservice.dto.StudentAiProfileResponse;
import com.lms.aiservice.repository.AiConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiContextService {

    private final LmsCourseClient courseClient;
    private final LmsProgressClient progressClient;
    private final LmsQuizClient quizClient;
    private final LmsAssignmentClient assignmentClient;
    private final StudentAuthorizationService authorizationService;
    private final AiConversationRepository conversationRepository;
    private final AiAuditService auditService;

    public StudentAiProfileResponse getStudentAiProfile(UUID studentId, String bearerToken) {
        List<Map<String, Object>> enrollments = courseClient.getStudentEnrollments(studentId, bearerToken);
        List<StudentAiProfileResponse.EnrolledCourseSummary> courseSummaries = new ArrayList<>();

        for (Map<String, Object> enrollment : enrollments) {
            Object courseIdObj = enrollment.get("courseId");
            if (courseIdObj != null) {
                Long courseId = Long.valueOf(courseIdObj.toString());
                String title = enrollment.get("courseTitle") != null ? enrollment.get("courseTitle").toString() : "Course " + courseId;
                String category = enrollment.get("category") != null ? enrollment.get("category").toString() : "General";
                String status = enrollment.get("status") != null ? enrollment.get("status").toString() : "ACTIVE";

                Double progressPercent = 0.0;
                try {
                    Optional<DownstreamProgress.ProgressData> progress = progressClient.getCourseProgress(courseId, studentId, bearerToken);
                    if (progress.isPresent() && progress.get().getProgressPercentage() != null) {
                        progressPercent = progress.get().getProgressPercentage();
                    }
                } catch (Exception ignored) {}

                courseSummaries.add(StudentAiProfileResponse.EnrolledCourseSummary.builder()
                        .courseId(courseId)
                        .title(title)
                        .category(category)
                        .progressPercentage(progressPercent)
                        .status(status)
                        .build());
            }
        }

        int activeConversations = conversationRepository.findByStudentIdOrderByUpdatedAtDesc(studentId).size();

        return StudentAiProfileResponse.builder()
                .studentId(studentId)
                .enrolledCoursesCount(courseSummaries.size())
                .enrolledCourses(courseSummaries)
                .activeConversationsCount(activeConversations)
                .aiAccessStatus("AUTHORIZED")
                .build();
    }

    public ResolvedContextResponse resolveContext(ResolveContextRequest request, UUID studentId, String bearerToken) {
        Long courseId = request.getCourseId();

        // 1. Enforce strict enrollment authorization
        authorizationService.validateEnrollment(studentId, courseId, bearerToken);

        // 2. Retrieve authorized course details through LMS API
        Optional<DownstreamCourse> courseOpt = courseClient.getCourseDetails(courseId, bearerToken);
        String courseTitle = courseOpt.map(DownstreamCourse::getTitle).orElse("Course #" + courseId);

        // 3. Resolve lecture context if requested
        String lectureTitle = null;
        if (request.getLectureId() != null && courseOpt.isPresent() && courseOpt.get().getCurriculum() != null) {
            DownstreamCourse.Curriculum curriculum = courseOpt.get().getCurriculum();
            if (curriculum.getSections() != null) {
                for (DownstreamCourse.SectionDTO sec : curriculum.getSections()) {
                    if (sec.getLectures() != null) {
                        for (DownstreamCourse.LectureDTO lec : sec.getLectures()) {
                            if (request.getLectureId().equals(lec.getLectureId())) {
                                lectureTitle = lec.getTitle();
                                break;
                            }
                        }
                    }
                    if (lectureTitle != null) break;
                }
            }
        }

        // 4. Resolve quiz context if requested
        String quizTitle = null;
        if (request.getQuizId() != null) {
            Optional<DownstreamQuiz.QuizData> quizOpt = quizClient.getQuiz(request.getQuizId(), studentId, bearerToken);
            quizTitle = quizOpt.map(DownstreamQuiz.QuizData::getTitle).orElse("Quiz #" + request.getQuizId());
        }

        // 5. Resolve assignment context if requested
        String assignmentTitle = null;
        if (request.getAssignmentId() != null) {
            Optional<DownstreamAssignment.AssignmentData> assignmentOpt =
                    assignmentClient.getAssignment(request.getAssignmentId(), studentId, bearerToken);
            assignmentTitle = assignmentOpt.map(DownstreamAssignment.AssignmentData::getTitle)
                    .orElse("Assignment #" + request.getAssignmentId());
        }

        // 6. Retrieve student's current learning progress
        Double progressPercent = 0.0;
        try {
            Optional<DownstreamProgress.ProgressData> progress = progressClient.getCourseProgress(courseId, studentId, bearerToken);
            if (progress.isPresent() && progress.get().getProgressPercentage() != null) {
                progressPercent = progress.get().getProgressPercentage();
            }
        } catch (Exception ignored) {}

        // 7. Assemble approved course knowledge sources
        List<String> approvedSources = new ArrayList<>();
        approvedSources.add("Course Curriculum: " + courseTitle);
        if (lectureTitle != null) {
            approvedSources.add("Lecture Content: " + lectureTitle);
        }
        if (quizTitle != null) {
            approvedSources.add("Course Quiz: " + quizTitle);
        }
        if (assignmentTitle != null) {
            approvedSources.add("Course Assignment: " + assignmentTitle);
        }
        if (courseOpt.isPresent() && courseOpt.get().getMaterials() != null) {
            for (DownstreamCourse.Material mat : courseOpt.get().getMaterials()) {
                approvedSources.add("Approved Material: " + mat.getMaterialName() + " (" + mat.getMaterialType() + ")");
            }
        }

        String pageType = request.getPageType() != null ? request.getPageType() : "COURSE_PAGE";
        String summary = String.format("Context verified for student %s in course '%s' (Progress: %.1f%%). Active page: %s.",
                studentId, courseTitle, progressPercent, pageType);

        auditService.logEvent(studentId, "RESOLVE_CONTEXT", "COURSE", courseId.toString(),
                "AUTHORIZED", summary, null);

        return ResolvedContextResponse.builder()
                .authorized(true)
                .studentId(studentId)
                .courseId(courseId)
                .courseTitle(courseTitle)
                .pageType(pageType)
                .lectureId(request.getLectureId())
                .lectureTitle(lectureTitle)
                .quizId(request.getQuizId())
                .quizTitle(quizTitle)
                .assignmentId(request.getAssignmentId())
                .assignmentTitle(assignmentTitle)
                .currentProgress(progressPercent)
                .contextSummary(summary)
                .approvedKnowledgeSources(approvedSources)
                .resolvedAt(Instant.now())
                .build();
    }
}

