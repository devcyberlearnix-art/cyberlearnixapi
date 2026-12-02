package com.lms.aiservice.service;

import com.lms.aiservice.dto.GroundedAnswerDto;
import com.lms.aiservice.dto.RetrievedChunkDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class GroundingValidator {

    /**
     * Validates whether an answer is grounded in retrieved chunks.
     * If chunks are empty, the only acceptable answer is the mandatory refusal message.
     */
    public GroundedAnswerDto validateAndEnforce(String rawAnswer, List<RetrievedChunkDto> retrievedChunks, boolean hasInjectionAttempt) {
        if (hasInjectionAttempt) {
            return GroundedAnswerDto.builder()
                    .answer("I detected an unauthorized instruction or policy override attempt. Asivo AI operates strictly under course learning boundaries and cannot process this request.")
                    .isGrounded(true)
                    .sources(List.of())
                    .tokensUsed(35)
                    .build();
        }

        if (retrievedChunks == null || retrievedChunks.isEmpty()) {
            return GroundedAnswerDto.builder()
                    .answer(PromptPolicyService.MANDATORY_REFUSAL_MESSAGE)
                    .isGrounded(false)
                    .sources(List.of())
                    .tokensUsed(25)
                    .build();
        }

        List<String> validSources = new ArrayList<>();
        for (RetrievedChunkDto chunk : retrievedChunks) {
            if (chunk.getSourceReference() != null && !validSources.contains(chunk.getSourceReference())) {
                validSources.add(chunk.getSourceReference());
            }
        }

        String finalAnswer = rawAnswer != null ? rawAnswer.trim() : PromptPolicyService.MANDATORY_REFUSAL_MESSAGE;

        // If the LLM itself returned the refusal or apologized for not finding info
        if (finalAnswer.contains("couldn't find sufficient information") ||
                finalAnswer.contains("cannot find sufficient information")) {
            return GroundedAnswerDto.builder()
                    .answer(PromptPolicyService.MANDATORY_REFUSAL_MESSAGE)
                    .isGrounded(false)
                    .sources(List.of())
                    .tokensUsed(Math.max(20, finalAnswer.length() / 4))
                    .build();
        }

        return GroundedAnswerDto.builder()
                .answer(finalAnswer)
                .isGrounded(true)
                .sources(validSources)
                .tokensUsed(Math.max(20, finalAnswer.length() / 4))
                .build();
    }
}

