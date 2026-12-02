package com.lms.aiservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CodeReviewRequest {
    @NotNull(message = "courseId is required")
    private Long courseId;
    private Long lectureId;
    @NotNull(message = "codeSnippet is required")
    @Size(max = 20000, message = "codeSnippet cannot exceed 20000 characters")
    private String codeSnippet;
    private String errorMessage;
    private UUID conversationId;
}

