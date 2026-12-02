package com.example.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageValidationResult {
    private boolean valid;
    private String errorMessage;
    private Integer width;
    private Integer height;
    private String aspectRatio;
    private String mimeType;
    private Long fileSize;
}

