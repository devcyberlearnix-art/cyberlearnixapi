package com.lms.aiservice.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.client.LmsProgressClient;
import com.lms.aiservice.dto.*;
import com.lms.aiservice.entity.AiLearningMemory;
import com.lms.aiservice.entity.AiStudyPlan;
import com.lms.aiservice.repository.AiLearningMemoryRepository;
import com.lms.aiservice.repository.AiStudyPlanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningIntelligenceService {

    private final LmsCourseClient courseClient;
    private final LmsProgressClient progressClient;
    private final StudentAuthorizationService authorizationService;
    private final AiLearningMemoryRepository memoryRepository;
    private final AiStudyPlanRepository studyPlanRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public LearningSummaryResponse getLearningSummary(UUID studentId, Long courseId, String bearerToken) {
        // Enforce student enrollment
        authorizationService.validateEnrollment(studentId, courseId, bearerToken);

        Optional<DownstreamCourse> courseOpt = courseClient.getCourseDetails(courseId, bearerToken);
        String courseTitle = courseOpt.map(DownstreamCourse::getTitle).orElse("Course #" + courseId);

        Double progressPercent = 0.0;
        int completedLectures = 0;
        int totalLectures = 0;

        try {
            Optional<DownstreamProgress.ProgressData> progOpt = progressClient.getCourseProgress(courseId, studentId, bearerToken);
            if (progOpt.isPresent()) {
                DownstreamProgress.ProgressData p = progOpt.get();
                if (p.getProgressPercentage() != null) progressPercent = p.getProgressPercentage();
                if (p.getCompletedLectures() != null) completedLectures = p.getCompletedLectures();
                if (p.getTotalLectures() != null) totalLectures = p.getTotalLectures();
            }
        } catch (Exception ignored) {}

        // Retrieve weak topics recorded in learning memory
        List<AiLearningMemory> memories = memoryRepository.findByStudentIdAndCourseIdOrderByUpdatedAtDesc(studentId, courseId);
        List<WeakTopicDto> weakTopics = new ArrayList<>();
        for (AiLearningMemory mem : memories) {
            if ("WEAK_TOPIC".equalsIgnoreCase(mem.getMemoryType()) || "REPEATED_MISTAKE".equalsIgnoreCase(mem.getMemoryType())) {
                weakTopics.add(WeakTopicDto.builder()
                        .topic(mem.getTopic())
                        .detail(mem.getDetail())
                        .confidence(mem.getConfidenceScore())
                        .recommendedRevisionSource(String.format("Course: %s | Revision Module: %s", courseTitle, mem.getTopic()))
                        .build());
            }
        }

        // Determine next recommended lecture
        String nextLecture = "Module 01: Core Concepts - Checkpoint";
        List<String> recommendations = new ArrayList<>();

        if (progressPercent < 20.0) {
            nextLecture = "Foundational Concepts & Syntax Walkthrough";
            recommendations.add("Start with lesson video and practical code walkthroughs.");
            recommendations.add("Complete checkpoint practice questions after each section.");
        } else if (progressPercent < 75.0) {
            nextLecture = "Applied Exercises & Intermediate Techniques";
            recommendations.add("Focus on working code examples and review key method patterns.");
            if (!weakTopics.isEmpty()) {
                recommendations.add("Revise identified weak topic: " + weakTopics.get(0).getTopic());
            }
        } else {
            nextLecture = "Capstone Course Project & Final Assessment Review";
            recommendations.add("Review summary notes and attempt the practical course assignment.");
            recommendations.add("Take practice assessment questions to test concept retention.");
        }

        return LearningSummaryResponse.builder()
                .studentId(studentId)
                .courseId(courseId)
                .courseTitle(courseTitle)
                .progressPercentage(progressPercent)
                .completedLectures(completedLectures)
                .totalLectures(totalLectures)
                .weakTopics(weakTopics)
                .nextRecommendedLecture(nextLecture)
                .recommendations(recommendations)
                .build();
    }

    @Transactional
    public WeakTopicDto recordWeakTopic(UUID studentId, Long courseId, String topic, String detail, Double confidence) {
        AiLearningMemory memory = AiLearningMemory.builder()
                .studentId(studentId)
                .courseId(courseId)
                .memoryType("WEAK_TOPIC")
                .topic(topic)
                .detail(detail)
                .confidenceScore(confidence != null ? confidence : 0.85)
                .build();
        memory = memoryRepository.save(memory);

        return WeakTopicDto.builder()
                .topic(memory.getTopic())
                .detail(memory.getDetail())
                .confidence(memory.getConfidenceScore())
                .recommendedRevisionSource("Course #" + courseId + " | Topic: " + topic)
                .build();
    }

    @Transactional
    public StudyPlanResponse createStudyPlan(UUID studentId, CreateStudyPlanRequest request, String bearerToken) {
        Long courseId = request.getCourseId();
        authorizationService.validateEnrollment(studentId, courseId, bearerToken);

        Optional<DownstreamCourse> courseOpt = courseClient.getCourseDetails(courseId, bearerToken);
        String courseTitle = courseOpt.map(DownstreamCourse::getTitle).orElse("Course #" + courseId);

        int targetDays = request.getTargetDays() > 0 ? request.getTargetDays() : 30;
        int dailyMinutes = request.getDailyMinutes() > 0 ? request.getDailyMinutes() : 60;
        String goal = request.getGoalDescription() != null && !request.getGoalDescription().isBlank()
                ? request.getGoalDescription()
                : "Master " + courseTitle + " with daily practice";

        List<StudyMilestoneDto> milestones = generateRealisticMilestones(courseTitle, targetDays, dailyMinutes);

        String planJson;
        try {
            planJson = objectMapper.writeValueAsString(milestones);
        } catch (Exception e) {
            planJson = "[]";
        }

        AiStudyPlan plan = AiStudyPlan.builder()
                .studentId(studentId)
                .courseId(courseId)
                .title(targetDays + "-Day Structured Roadmap: " + courseTitle)
                .goalDescription(goal)
                .targetDays(targetDays)
                .dailyMinutes(dailyMinutes)
                .planData(planJson)
                .status("ACTIVE")
                .build();
        plan = studyPlanRepository.save(plan);

        return StudyPlanResponse.builder()
                .planUuid(plan.getPlanUuid())
                .courseId(courseId)
                .courseTitle(courseTitle)
                .title(plan.getTitle())
                .goalDescription(plan.getGoalDescription())
                .targetDays(plan.getTargetDays())
                .dailyMinutes(plan.getDailyMinutes())
                .milestones(milestones)
                .status(plan.getStatus())
                .createdAt(plan.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public List<StudyPlanResponse> getStudentStudyPlans(UUID studentId, Long courseId) {
        List<AiStudyPlan> plans = courseId != null
                ? studyPlanRepository.findByStudentIdAndCourseIdOrderByUpdatedAtDesc(studentId, courseId)
                : studyPlanRepository.findByStudentIdOrderByUpdatedAtDesc(studentId);

        List<StudyPlanResponse> result = new ArrayList<>();
        for (AiStudyPlan plan : plans) {
            List<StudyMilestoneDto> milestones = new ArrayList<>();
            try {
                milestones = objectMapper.readValue(plan.getPlanData(), new TypeReference<List<StudyMilestoneDto>>() {});
            } catch (Exception ignored) {}

            result.add(StudyPlanResponse.builder()
                    .planUuid(plan.getPlanUuid())
                    .courseId(plan.getCourseId())
                    .title(plan.getTitle())
                    .goalDescription(plan.getGoalDescription())
                    .targetDays(plan.getTargetDays())
                    .dailyMinutes(plan.getDailyMinutes())
                    .milestones(milestones)
                    .status(plan.getStatus())
                    .createdAt(plan.getCreatedAt())
                    .build());
        }
        return result;
    }

    private List<StudyMilestoneDto> generateRealisticMilestones(String courseTitle, int totalDays, int dailyMinutes) {
        List<StudyMilestoneDto> milestones = new ArrayList<>();
        int interval = Math.max(1, totalDays / 5);

        milestones.add(StudyMilestoneDto.builder()
                .dayNumber(1)
                .focusTopic("Foundations & Environment Setup in " + courseTitle)
                .estimatedMinutes(dailyMinutes)
                .tasks(List.of("Watch introductory lecture", "Review curriculum objectives", "Complete lesson 1 practice exercises"))
                .build());

        milestones.add(StudyMilestoneDto.builder()
                .dayNumber(interval)
                .focusTopic("Core Principles & Syntax Patterns")
                .estimatedMinutes(dailyMinutes)
                .tasks(List.of("Study core language structures", "Implement code example locally", "Take section checkpoint quiz"))
                .build());

        milestones.add(StudyMilestoneDto.builder()
                .dayNumber(interval * 2)
                .focusTopic("Intermediate Data Flow & Practical Architecture")
                .estimatedMinutes(dailyMinutes)
                .tasks(List.of("Analyze lecture code samples", "Debug deliberate error exercises", "Review instructor lecture notes"))
                .build());

        milestones.add(StudyMilestoneDto.builder()
                .dayNumber(interval * 3)
                .focusTopic("Weak Topic Consolidation & Socratic Review")
                .estimatedMinutes(dailyMinutes)
                .tasks(List.of("Revisit checkpoint mistakes", "Ask Asivo AI for step-by-step explanations", "Test conceptual retention"))
                .build());

        milestones.add(StudyMilestoneDto.builder()
                .dayNumber(totalDays)
                .focusTopic("Practical Course Project & Final Milestone")
                .estimatedMinutes(dailyMinutes)
                .tasks(List.of("Complete published practical project requirements", "Review submission rubric", "Generate comprehensive revision flashcards"))
                .build());

        return milestones;
    }
}

