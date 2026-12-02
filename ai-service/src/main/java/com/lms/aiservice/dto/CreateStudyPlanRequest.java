package com.lms.aiservice.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStudyPlanRequest {
    @NotNull(message = "courseId is required")
    private Long courseId;

    private String goalDescription;

    @Min(value = 1, message = "targetDays must be at least 1")
    @Max(value = 365, message = "targetDays cannot exceed 365")
    @Builder.Default
    private int targetDays = 30;

    @Min(value = 15, message = "dailyMinutes must be at least 15")
    @Max(value = 480, message = "dailyMinutes cannot exceed 480")
    @Builder.Default
    private int dailyMinutes = 60;
}

