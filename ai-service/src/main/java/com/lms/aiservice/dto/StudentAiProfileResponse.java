package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentAiProfileResponse {
    private UUID studentId;
    private int enrolledCoursesCount;
    private List<EnrolledCourseSummary> enrolledCourses;
    private int activeConversationsCount;
    private String aiAccessStatus;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EnrolledCourseSummary {
        private Long courseId;
        private String title;
        private String category;
        private Double progressPercentage;
        private String status;
    }
}

