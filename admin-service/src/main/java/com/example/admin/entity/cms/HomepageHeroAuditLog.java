package com.example.admin.entity.cms;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "homepage_hero_audit_logs",
       indexes = {
           @Index(name = "idx_hero_audit_hero_id", columnList = "hero_id"),
           @Index(name = "idx_hero_audit_performed_at", columnList = "performed_at")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HomepageHeroAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "hero_id", nullable = false)
    private UUID heroId;

    @Column(nullable = false, length = 50)
    private String action; // CREATE, UPDATE, PUBLISH, UNPUBLISH, SOFT_DELETE, RESTORE

    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @Column(name = "performed_at", nullable = false, updatable = false)
    private LocalDateTime performedAt;

    @Column(name = "snapshot_json", columnDefinition = "TEXT")
    private String snapshotJson;

    @Column(length = 500)
    private String notes;

    @PrePersist
    protected void onCreate() {
        if (id == null) id = UUID.randomUUID();
        if (performedAt == null) performedAt = LocalDateTime.now();
    }
}

