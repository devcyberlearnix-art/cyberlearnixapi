package com.lms.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DownstreamQuiz {
    private boolean success;
    private String message;
    private QuizData data;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QuizData {
        private Long id;
        private Long courseId;
        private Long sectionId;
        private String title;
        private String description;
        private Integer timeLimitMinutes;
        private Integer passingScore;
        private Integer totalQuestions;
        private List<QuestionDTO> questions;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class QuestionDTO {
        private Long id;
        private String questionText;
        private String questionType;
        private Integer points;
        private List<OptionDTO> options;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OptionDTO {
        private Long id;
        private String optionText;
    }
}

