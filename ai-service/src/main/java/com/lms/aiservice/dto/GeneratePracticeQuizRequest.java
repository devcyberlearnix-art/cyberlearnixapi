package com.lms.aiservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class GeneratePracticeQuizRequest {
    @NotNull(message = "courseId is required")
    private Long courseId;
    private Long lectureId;
    @Builder.Default
    private String difficulty = "INTERMEDIATE";
    @Min(value = 1, message = "questionCount must be at least 1")
    @Max(value = 20, message = "questionCount cannot exceed 20")
    @Builder.Default
    private int questionCount = 5;
    private UUID conversationId;
}

