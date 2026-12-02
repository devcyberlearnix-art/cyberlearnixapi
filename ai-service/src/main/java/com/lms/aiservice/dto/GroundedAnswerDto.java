package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GroundedAnswerDto {
    private String answer;
    private boolean isGrounded;
    @Builder.Default
    private List<String> sources = new ArrayList<>();
    private int tokensUsed;
}

