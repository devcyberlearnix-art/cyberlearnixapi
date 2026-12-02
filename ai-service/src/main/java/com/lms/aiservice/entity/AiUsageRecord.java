package com.lms.aiservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ai_usage_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiUsageRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "record_uuid", nullable = false, unique = true)
    private UUID recordUuid;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(name = "course_id")
    private Long courseId;

    @Column(name = "request_count", nullable = false)
    private Integer requestCount;

    @Column(name = "estimated_tokens", nullable = false)
    private Integer estimatedTokens;

    @Column(name = "usage_date", nullable = false)
    private LocalDate usageDate;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.recordUuid == null) {
            this.recordUuid = UUID.randomUUID();
        }
        if (this.requestCount == null) {
            this.requestCount = 1;
        }
        if (this.estimatedTokens == null) {
            this.estimatedTokens = 0;
        }
        if (this.usageDate == null) {
            this.usageDate = LocalDate.now();
        }
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}

