package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageDTO {
    private UUID messageId;
    private String role;
    private String content;
    private String pageType;
    private Long lectureId;
    private Long quizId;
    private Long assignmentId;
    private LocalDateTime createdAt;
}

