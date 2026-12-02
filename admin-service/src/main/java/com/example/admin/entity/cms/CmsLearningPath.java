package com.example.admin.entity.cms;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cms_learning_paths",
       indexes = {
           @Index(name = "idx_learning_paths_order", columnList = "display_order"),
           @Index(name = "idx_learning_paths_published", columnList = "is_published")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CmsLearningPath {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 255)
    private String tagline;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    @Builder.Default
    private String skills = "[]";

    @Column(length = 100)
    private String duration;

    @Column(name = "courses_count", nullable = false)
    @Builder.Default
    private Integer coursesCount = 0;

    @Column(length = 255)
    private String salary;

    @Column(length = 255)
    private String destination;

    @Column(length = 100)
    private String icon;

    @Column(name = "display_order", nullable = false)
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "is_published", nullable = false)
    @Builder.Default
    private Boolean isPublished = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Transient
    public List<String> getSkillsParsed() {
        if (skills == null || skills.isBlank()) {
            return new ArrayList<>();
        }
        try {
            return MAPPER.readValue(skills, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return List.of(skills.split(",\\s*"));
        }
    }
}
