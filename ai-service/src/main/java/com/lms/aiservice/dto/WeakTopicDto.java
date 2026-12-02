package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeakTopicDto {
    private String topic;
    private String detail;
    private Double confidence;
    private String recommendedRevisionSource;
}

