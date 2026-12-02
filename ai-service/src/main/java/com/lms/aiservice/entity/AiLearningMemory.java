package com.lms.aiservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_learning_memory")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiLearningMemory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "memory_uuid", nullable = false, unique = true)
    private UUID memoryUuid;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "memory_type", nullable = false)
    private String memoryType;

    @Column(name = "topic", nullable = false)
    private String topic;

    @Column(name = "detail", nullable = false, columnDefinition = "TEXT")
    private String detail;

    @Column(name = "confidence_score", nullable = false)
    private Double confidenceScore;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        if (this.memoryUuid == null) {
            this.memoryUuid = UUID.randomUUID();
        }
        if (this.confidenceScore == null) {
            this.confidenceScore = 1.0;
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

