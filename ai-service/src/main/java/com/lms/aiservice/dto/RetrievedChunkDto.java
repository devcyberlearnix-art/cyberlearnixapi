package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrievedChunkDto {
    private String chunkUuid;
    private Long courseId;
    private Long sectionId;
    private Long lectureId;
    private String content;
    private String sourceReference;
    private Double similarity;
}

