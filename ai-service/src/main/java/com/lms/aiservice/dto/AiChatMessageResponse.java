package com.lms.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiChatMessageResponse {
    private UUID messageId;
    private UUID conversationId;
    private String role;
    private String content;
    private String status;
    private String phase;
    private boolean contextEnforced;
    private boolean grounded;
    private java.util.List<String> sources;
    private int tokensUsed;
    private String approvedSourcePolicy;
    private String acknowledgement;
    private Instant timestamp;
}

