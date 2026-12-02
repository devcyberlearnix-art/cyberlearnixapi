package com.lms.aiservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolveContextRequest {

    private String pageType; // COURSE_PAGE, LECTURE_PAGE, QUIZ_PAGE, ASSIGNMENT_PAGE, GENERAL

    @NotNull(message = "Course ID is required for context resolution")
    private Long courseId;

    private Long lectureId;
    private Long quizId;
    private Long assignmentId;
    private UUID conversationId;
}

