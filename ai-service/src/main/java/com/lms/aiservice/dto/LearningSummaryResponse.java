package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LearningSummaryResponse {
    private UUID studentId;
    private Long courseId;
    private String courseTitle;
    private Double progressPercentage;
    private int completedLectures;
    private int totalLectures;
    @Builder.Default
    private List<WeakTopicDto> weakTopics = new ArrayList<>();
    private String nextRecommendedLecture;
    @Builder.Default
    private List<String> recommendations = new ArrayList<>();
}

