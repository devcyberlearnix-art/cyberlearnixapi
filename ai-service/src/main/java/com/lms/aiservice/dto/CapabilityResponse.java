package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CapabilityResponse {
    private String capability;
    private String title;
    private String content;
    @Builder.Default
    private List<String> sources = new ArrayList<>();
    private boolean grounded;
    private int tokensUsed;
    private UUID conversationId;
    private Instant timestamp;
}

