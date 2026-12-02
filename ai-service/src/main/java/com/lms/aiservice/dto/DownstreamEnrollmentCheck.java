package com.lms.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DownstreamEnrollmentCheck {
    private boolean success;
    private String message;
    private EnrollmentCheckData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EnrollmentCheckData {
        private Long courseId;
        private String courseTitle;
        private UUID studentId;
        private boolean enrolled;
        private String status;
    }
}

