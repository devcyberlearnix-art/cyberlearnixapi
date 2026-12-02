package com.lms.aiservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateConversationRequest {

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotBlank(message = "Conversation title is required")
    @Size(max = 255, message = "Title cannot exceed 255 characters")
    private String title;
}

