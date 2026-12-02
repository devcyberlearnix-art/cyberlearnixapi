package com.example.admin.entity.cms;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "homepage_heroes",
       indexes = {
           @Index(name = "idx_heroes_status", columnList = "status"),
           @Index(name = "idx_heroes_priority", columnList = "display_priority"),
           @Index(name = "idx_heroes_deleted", columnList = "is_deleted"),
           @Index(name = "idx_heroes_created", columnList = "created_at")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomepageHero {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "campaign_name", nullable = false, length = 150)
    private String campaignName;

    @Column(name = "badge_text", length = 100)
    private String badgeText;

    @Column(name = "secondary_badge_text", length = 100)
    private String secondaryBadgeText;

    @Column(nullable = false, length = 250)
    private String heading;

    @Column(name = "heading_emphasis", length = 150)
    private String headingEmphasis;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "primary_cta_text", length = 100)
    private String primaryCtaText;

    @Column(name = "primary_cta_url", length = 500)
    private String primaryCtaUrl;

    @Column(name = "primary_cta_visible", nullable = false)
    @Builder.Default
    private Boolean primaryCtaVisible = true;

    @Column(name = "secondary_cta_text", length = 100)
    private String secondaryCtaText;

    @Column(name = "secondary_cta_url", length = 500)
    private String secondaryCtaUrl;

    @Column(name = "secondary_cta_visible", nullable = false)
    @Builder.Default
    private Boolean secondaryCtaVisible = true;

    @Column(name = "desktop_image_url", length = 500)
    private String desktopImageUrl;

    @Column(name = "mobile_image_url", length = 500)
    private String mobileImageUrl;

    @Column(name = "search_placeholder", length = 200)
    private String searchPlaceholder;

    @Column(name = "search_visible", nullable = false)
    @Builder.Default
    private Boolean searchVisible = true;

    @Column(name = "text_alignment", nullable = false, length = 20)
    @Builder.Default
    private String textAlignment = "center";

    @Column(name = "styling_json", columnDefinition = "TEXT")
    private String stylingJson;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "DRAFT"; // DRAFT, PUBLISHED, ARCHIVED

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "display_priority", nullable = false)
    @Builder.Default
    private Integer displayPriority = 0;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private Boolean isDeleted = false;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by", length = 100)
    private String deletedBy;

    @Column(nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "created_by", length = 100)
    private String createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "published_by", length = 100)
    private String publishedBy;

    @Column(name = "published_at")
    private LocalDateTime publishedAt;

    @PrePersist
    protected void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (updatedAt == null) updatedAt = LocalDateTime.now();
        if (isDeleted == null) isDeleted = false;
        if (version == null) version = 1;
        if (displayPriority == null) displayPriority = 0;
        if (primaryCtaVisible == null) primaryCtaVisible = true;
        if (secondaryCtaVisible == null) secondaryCtaVisible = true;
        if (searchVisible == null) searchVisible = true;
        if (textAlignment == null) textAlignment = "center";
        if (status == null) status = "DRAFT";
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

