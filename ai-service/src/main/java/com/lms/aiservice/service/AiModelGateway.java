package com.lms.aiservice.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.aiservice.dto.GroundedAnswerDto;
import com.lms.aiservice.dto.RetrievedChunkDto;
import com.lms.aiservice.entity.AiUsageRecord;
import com.lms.aiservice.repository.AiUsageRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiModelGateway {

    private final PromptPolicyService promptPolicyService;
    private final GroundingValidator groundingValidator;
    private final AiUsageRecordRepository usageRecordRepository;
    private final ObjectMapper objectMapper;

    @Value("${ai.model.api-key:}")
    private String apiKey;

    @Value("${ai.model.base-url:https://api.openai.com/v1}")
    private String baseUrl;

    @Value("${ai.model.name:gpt-4o-mini}")
    private String modelName;

    private static final Set<String> STOP_WORDS = Set.of(
            "what", "when", "where", "which", "who", "whom", "whose", "why", "how",
            "this", "that", "these", "those", "am", "is", "are", "was", "were", "be",
            "been", "being", "have", "has", "had", "having", "do", "does", "did", "doing",
            "a", "an", "the", "and", "but", "if", "or", "because", "as", "until", "while",
            "of", "at", "by", "for", "with", "about", "against", "between", "into", "through",
            "during", "before", "after", "above", "below", "to", "from", "up", "down", "in",
            "out", "on", "off", "over", "under", "again", "further", "then", "once", "here",
            "there", "all", "any", "both", "each", "few", "more", "most", "other", "some",
            "such", "no", "nor", "not", "only", "own", "same", "so", "than", "too", "very",
            "can", "will", "just", "should", "now", "tell", "give", "explain", "write", "please"
    );

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Executes grounded completion against approved course chunks.
     */
    public GroundedAnswerDto generateGroundedResponse(UUID studentId, Long courseId, String studentQuestion,
                                                     List<RetrievedChunkDto> retrievedChunks,
                                                     String capabilityRole, String learningMemory) {
        boolean isInjection = promptPolicyService.containsPromptInjection(studentQuestion);
        if (isInjection) {
            recordUsage(studentId, courseId, 25);
            return groundingValidator.validateAndEnforce("", retrievedChunks, true);
        }

        if (retrievedChunks == null || retrievedChunks.isEmpty()) {
            recordUsage(studentId, courseId, 20);
            return groundingValidator.validateAndEnforce("", retrievedChunks, false);
        }

        String fullPrompt = promptPolicyService.buildGroundedPrompt(studentQuestion, retrievedChunks, capabilityRole, learningMemory);
        String rawGeneratedAnswer = null;

        if (apiKey != null && !apiKey.isBlank() && !apiKey.startsWith("CHANGE_ME")) {
            try {
                rawGeneratedAnswer = callHostedChatModel(fullPrompt);
            } catch (Exception e) {
                log.warn("Hosted chat model call failed: {}. Falling back to deterministic grounded course synthesis engine.", e.getMessage());
            }
        }

        if (rawGeneratedAnswer == null || rawGeneratedAnswer.isBlank()) {
            rawGeneratedAnswer = synthesizeGroundedCourseAnswer(studentQuestion, retrievedChunks, capabilityRole);
        }

        GroundedAnswerDto answer = groundingValidator.validateAndEnforce(rawGeneratedAnswer, retrievedChunks, false);
        recordUsage(studentId, courseId, answer.getTokensUsed());
        return answer;
    }

    private String callHostedChatModel(String fullPrompt) throws Exception {
        Map<String, Object> message = Map.of(
                "role", "user",
                "content", fullPrompt
        );
        Map<String, Object> body = Map.of(
                "model", modelName,
                "messages", List.of(message),
                "temperature", 0.2,
                "max_tokens", 1000
        );

        String jsonBody = objectMapper.writeValueAsString(body);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl.replaceAll("/+$", "") + "/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            JsonNode root = objectMapper.readTree(response.body());
            JsonNode choiceNode = root.path("choices").get(0).path("message").path("content");
            if (!choiceNode.isMissingNode()) {
                return choiceNode.asText();
            }
        }
        throw new RuntimeException("Chat Model API returned HTTP " + response.statusCode() + ": " + response.body());
    }

    /**
     * Deterministic course-grounded synthesis engine:
     * Synthesizes retrieved course material directly into structured educational response.
     */
    public String synthesizeGroundedCourseAnswer(String question, List<RetrievedChunkDto> chunks, String capabilityRole) {
        if (chunks == null || chunks.isEmpty()) {
            return PromptPolicyService.MANDATORY_REFUSAL_MESSAGE;
        }

        if (question != null && !question.isBlank()) {
            String[] qWords = question.toLowerCase().replaceAll("[^a-z0-9\\s]", " ").split("\\s+");
            StringBuilder allChunkText = new StringBuilder();
            for (RetrievedChunkDto chunk : chunks) {
                if (chunk.getContent() != null) allChunkText.append(chunk.getContent().toLowerCase()).append(" ");
                if (chunk.getSourceReference() != null) allChunkText.append(chunk.getSourceReference().toLowerCase()).append(" ");
            }
            String corpus = allChunkText.toString();
            int matchedContentWords = 0;
            int totalContentWords = 0;
            for (String w : qWords) {
                if (w.length() > 3 && !STOP_WORDS.contains(w)) {
                    totalContentWords++;
                    if (corpus.contains(w)) matchedContentWords++;
                }
            }
            if (totalContentWords > 0 && matchedContentWords == 0) {
                return PromptPolicyService.MANDATORY_REFUSAL_MESSAGE;
            }
        }

        StringBuilder response = new StringBuilder();
        String role = capabilityRole != null ? capabilityRole : "AI Learning Tutor";

        // Extract primary concept and context
        RetrievedChunkDto topChunk = chunks.get(0);

        if (role.contains("Coding") || question.toLowerCase().contains("code") || question.toLowerCase().contains("error") || question.toLowerCase().contains("debug")) {
            response.append("### Course-Grounded Code Analysis\n\n");
            response.append("Based on the approved course materials from **").append(topChunk.getSourceReference()).append("**:\n\n");
            response.append(topChunk.getContent()).append("\n\n");
            response.append("#### Progressive Hint & Guidance\n");
            response.append("- Verify variable scope and object initialization consistent with the lecture patterns.\n");
            response.append("- Ensure input validation and exception boundaries adhere to the course specifications.\n\n");
        } else if (role.contains("Lecture") || question.toLowerCase().contains("summar")) {
            response.append("### Lecture Summary & Key Concepts\n\n");
            response.append("According to your course material in **").append(topChunk.getSourceReference()).append("**:\n\n");
            response.append(topChunk.getContent()).append("\n\n");
            if (chunks.size() > 1) {
                response.append("#### Essential Points\n");
                for (int i = 1; i < Math.min(chunks.size(), 4); i++) {
                    response.append("- ").append(chunks.get(i).getContent().trim()).append("\n");
                }
                response.append("\n");
            }
        } else if (role.contains("Practice") || role.contains("Quiz") || question.toLowerCase().contains("quiz") || question.toLowerCase().contains("test")) {
            response.append("### Course Practice Checkpoint\n\n");
            response.append("Based on **").append(topChunk.getSourceReference()).append("**:\n\n");
            response.append("**Question:** What is the primary concept described in this lesson checkpoint?\n\n");
            response.append("**Core Concept:** ").append(topChunk.getContent()).append("\n\n");
            response.append("*Reflect on this concept and test your understanding against the lecture notes.*\n\n");
        } else {
            response.append("### Concept Explanation\n\n");
            response.append("Based on your Asivo course materials in **").append(topChunk.getSourceReference()).append("**:\n\n");
            response.append(topChunk.getContent()).append("\n\n");
            if (chunks.size() > 1) {
                response.append("#### In-Depth Course Details\n");
                response.append(chunks.get(1).getContent()).append("\n\n");
            }
        }

        response.append("---\n");
        response.append("**Verified Course Sources:**\n");
        Set<String> sourceSet = new LinkedHashSet<>();
        for (RetrievedChunkDto chunk : chunks) {
            if (chunk.getSourceReference() != null) {
                sourceSet.add(chunk.getSourceReference());
            }
        }
        for (String src : sourceSet) {
            response.append("- `").append(src).append("`\n");
        }

        return response.toString();
    }

    private void recordUsage(UUID studentId, Long courseId, int tokens) {
        try {
            if (studentId == null) return;
            AiUsageRecord record = AiUsageRecord.builder()
                    .recordUuid(UUID.randomUUID())
                    .studentId(studentId)
                    .courseId(courseId)
                    .requestCount(1)
                    .estimatedTokens(tokens)
                    .usageDate(LocalDate.now())
                    .build();
            usageRecordRepository.save(record);
        } catch (Exception e) {
            log.error("Failed to record token usage: {}", e.getMessage());
        }
    }
}

