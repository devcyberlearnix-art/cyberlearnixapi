package com.lms.aiservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DownstreamCourse {
    private Long id;
    private String title;
    private String subtitle;
    private String description;
    private String category;
    private String level;
    private String language;
    private BigDecimal price;
    private UUID instructorId;
    private String instructorName;
    private String status;
    private Curriculum curriculum;
    private List<Material> materials;
    private List<Faq> faqs;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Curriculum {
        private Long courseId;
        private List<SectionDTO> sections;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class SectionDTO {
        private Long sectionId;
        private String title;
        private Integer orderIndex;
        private List<LectureDTO> lectures;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LectureDTO {
        private Long lectureId;
        private String title;
        private String description;
        private Integer duration;
        private Integer orderIndex;
        private Boolean previewEnabled;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Material {
        private Long id;
        private String materialName;
        private String materialType;
        private String fileUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Faq {
        private Long id;
        private String question;
        private String answer;
    }
}

