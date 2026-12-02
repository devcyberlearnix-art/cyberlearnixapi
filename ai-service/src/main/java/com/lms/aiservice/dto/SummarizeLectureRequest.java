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
public class SummarizeLectureRequest {
    @NotNull(message = "courseId is required")
    private Long courseId;
    @NotNull(message = "lectureId is required")
    private Long lectureId;
    private UUID conversationId;
}

