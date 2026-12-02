package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IngestCourseResponse {
    private Long courseId;
    private String status;
    private int documentsIngested;
    private int chunksIngested;
    private String message;
    private LocalDateTime timestamp;
}

