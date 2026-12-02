package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResolvedContextResponse {

    private boolean authorized;
    private UUID studentId;
    private Long courseId;
    private String courseTitle;
    private String pageType;
    private Long lectureId;
    private String lectureTitle;
    private Long quizId;
    private String quizTitle;
    private Long assignmentId;
    private String assignmentTitle;
    private Double currentProgress;
    private String contextSummary;
    private List<String> approvedKnowledgeSources;
    private Instant resolvedAt;
}

