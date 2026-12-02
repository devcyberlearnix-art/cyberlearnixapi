package com.lms.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DownstreamAssignment {
    private boolean success;
    private String message;
    private AssignmentData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class AssignmentData {
        private Long id;
        private Long courseId;
        private Long sectionId;
        private String title;
        private String description;
        private String instructions;
        private Integer maxScore;
        private LocalDateTime dueDate;
        private String status;
    }
}

