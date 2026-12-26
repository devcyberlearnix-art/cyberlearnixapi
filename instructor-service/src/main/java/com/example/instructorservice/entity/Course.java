package com.example.instructorservice.entity;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
@JsonInclude(JsonInclude.Include.NON_NULL)
@Entity
@Table(name = "course") // 🔥 add this
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {

    public enum CourseStatus {
        DRAFT,
        PENDING_REVIEW,
        PUBLISHED,
        ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String slug;
    @Column(length = 1000)
    private String thumbnailUrl;
    @Column(length = 1000)
    private String previewVideoUrl;
    private String title;
    @Column(length = 2000)
    private String description;
    private Double price;
    private String category;
    @Column(length = 500)
    private String subtitle;
    @Column(length = 50)
    private String language;  // e.g., "en"

    @Column(length = 50)
    private String level;     // e.g., "BEGINNER"
    @Enumerated(EnumType.STRING)
    private CourseStatus status;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> tags = new java.util.ArrayList<>();

    // Custom setter to handle builder pattern with @ElementCollection
    public void setTags(List<String> tags) {
        this.tags = tags != null ? new java.util.ArrayList<>(tags) : new java.util.ArrayList<>();
    }

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime publishedAt;
    private LocalDateTime archivedAt;

    @ManyToOne
    @JoinColumn(name = "instructor_id", nullable = false, columnDefinition = "uuid")
    private Instructor instructor;

    // Course Service Integration
    @Column(name = "course_service_id")
    private Long courseServiceId; // Reference to course ID in Course Service (port 8083)

    @Column(name = "sync_status")
    @Builder.Default
    private String syncStatus = "PENDING"; // PENDING, SYNCED, FAILED

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();

        if (this.status == null) {
            this.status = CourseStatus.DRAFT;
        }

        if (this.syncStatus == null) {
            this.syncStatus = "PENDING";
        }
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
