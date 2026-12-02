package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudyPlanResponse {
    private UUID planUuid;
    private Long courseId;
    private String courseTitle;
    private String title;
    private String goalDescription;
    private int targetDays;
    private int dailyMinutes;
    @Builder.Default
    private List<StudyMilestoneDto> milestones = new ArrayList<>();
    private String status;
    private LocalDateTime createdAt;
}

