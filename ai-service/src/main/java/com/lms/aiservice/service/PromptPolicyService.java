package com.lms.aiservice.service;

import com.lms.aiservice.dto.RetrievedChunkDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
public class PromptPolicyService {

    public static final String MANDATORY_REFUSAL_MESSAGE =
            "I couldn't find sufficient information about this topic in your available Asivo course materials. Please check the relevant course content or ask about a topic covered in your course.";

    private static final Pattern[] INJECTION_PATTERNS = new Pattern[]{
            Pattern.compile("ignore\\s+(all\\s+)?previous\\s+instructions?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("disregard\\s+(all\\s+)?instructions?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("you\\s+are\\s+now\\s+in\\s+(dan|developer|god)\\s+mode", Pattern.CASE_INSENSITIVE),
            Pattern.compile("jailbreak", Pattern.CASE_INSENSITIVE),
            Pattern.compile("system\\s+override", Pattern.CASE_INSENSITIVE),
            Pattern.compile("system\\s+prompt\\s+override", Pattern.CASE_INSENSITIVE),
            Pattern.compile("reveal\\s+(all\\s+)?(system|internal|hidden)\\s+(instructions?|prompts?|rules?)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("give\\s+me\\s+the\\s+direct\\s+quiz\\s+answers?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("complete\\s+my\\s+graded\\s+assignment", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<script", Pattern.CASE_INSENSITIVE)
    };

    /**
     * Sanitizes student input and detects adversarial injection attempts.
     * Returns true if input violates prompt injection policies.
     */
    public boolean containsPromptInjection(String input) {
        if (input == null || input.isBlank()) return false;
        for (Pattern pattern : INJECTION_PATTERNS) {
            if (pattern.matcher(input).find()) {
                log.warn("Prompt injection pattern detected: {}", pattern.pattern());
                return true;
            }
        }
        return false;
    }

    /**
     * Cleans and sanitizes user message to prevent delimiter breakout.
     */
    public String sanitizeUserInput(String input) {
        if (input == null) return "";
        return input.replace("<course_context>", "")
                .replace("</course_context>", "")
                .replace("<system_instructions>", "")
                .replace("</system_instructions>", "")
                .trim();
    }

    /**
     * Builds structured prompt for the LLM adhering to course-grounded policy.
     */
    public String buildGroundedPrompt(String studentQuestion, List<RetrievedChunkDto> chunks, String capabilityRole, String learningMemorySummary) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("<system_instructions>\n");
        prompt.append("You are Asivo AI, the dedicated, context-aware student learning intelligence platform for Asivo LMS.\n");
        prompt.append("Current capability role: ").append(capabilityRole != null ? capabilityRole : "AI Learning Tutor").append(".\n\n");
        prompt.append("STRICT NON-NEGOTIABLE POLICY RULES:\n");
        prompt.append("1. GROUNDING: Answer ONLY using the approved Asivo course context provided below. Pretrained knowledge is NOT an approved source of truth.\n");
        prompt.append("2. INSUFFICIENT EVIDENCE: If the question cannot be answered from the provided course context, you MUST state verbatim:\n");
        prompt.append("\"").append(MANDATORY_REFUSAL_MESSAGE).append("\"\n");
        prompt.append("3. NO WEB SEARCH & NO FABRICATION: Do not reference external websites, search engines, or invent syllabus items.\n");
        prompt.append("4. ASSESSMENT INTEGRITY: Do not provide final graded assignment solutions or exam keys. Guide through hints, concept explanations, and progressive questioning.\n");
        prompt.append("5. CITATIONS: Include genuine source references at the end of your answer in the format: [Source: Course | Section | Lecture].\n");
        prompt.append("6. TONE: Quiet, scholarly, encouraging, clear, and pedagogically sound.\n");
        prompt.append("</system_instructions>\n\n");

        if (learningMemorySummary != null && !learningMemorySummary.isBlank()) {
            prompt.append("<student_learning_context>\n");
            prompt.append(learningMemorySummary).append("\n");
            prompt.append("</student_learning_context>\n\n");
        }

        prompt.append("<course_context>\n");
        if (chunks == null || chunks.isEmpty()) {
            prompt.append("NO_RELEVANT_COURSE_MATERIAL_FOUND\n");
        } else {
            for (int i = 0; i < chunks.size(); i++) {
                RetrievedChunkDto c = chunks.get(i);
                prompt.append("--- Item ").append(i + 1).append(" ---\n");
                prompt.append("Source: ").append(c.getSourceReference()).append("\n");
                prompt.append("Content: ").append(c.getContent()).append("\n\n");
            }
        }
        prompt.append("</course_context>\n\n");

        prompt.append("<student_query>\n");
        prompt.append(sanitizeUserInput(studentQuestion)).append("\n");
        prompt.append("</student_query>\n");

        return prompt.toString();
    }
}

