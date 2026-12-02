package com.lms.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DownstreamProgress {
    private boolean success;
    private String message;
    private ProgressData data;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ProgressData {
        private Long courseId;
        private Double progressPercentage;
        private Integer completedLectures;
        private Integer totalLectures;
        private Long lastAccessedLectureId;
        private String lastAccessedLectureTitle;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LectureProgressData {
        private Long lectureId;
        private String lectureTitle;
        private Boolean completed;
        private Integer watchedSeconds;
    }
}

