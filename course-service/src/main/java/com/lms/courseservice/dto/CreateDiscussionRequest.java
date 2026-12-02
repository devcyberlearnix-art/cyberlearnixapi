package com.lms.courseservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDiscussionRequest {

    private String title;

    @NotBlank(message = "Discussion content is required")
    private String content;

    private String type; // "qa" or "stream"

    private Long lectureId;

    private Long sectionId;

    private String userName;

    private String userAvatar;
}

