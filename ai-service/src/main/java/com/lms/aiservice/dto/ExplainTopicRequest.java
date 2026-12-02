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
public class ExplainTopicRequest {
    @NotNull(message = "courseId is required")
    private Long courseId;
    @NotNull(message = "topic is required")
    private String topic;
    @Builder.Default
    private String difficultyLevel = "BEGINNER";
    private UUID conversationId;
}

