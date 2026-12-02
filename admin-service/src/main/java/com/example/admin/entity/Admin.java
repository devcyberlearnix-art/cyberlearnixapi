package com.example.admin.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "admins")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Admin {

    @Id
    private UUID id;

    @PrePersist
    public void onPrePersist() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onPreUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Column(nullable = false, unique = true)
    private String email; // Indexed

    @Column(nullable = false)
    private String password; // BCrypt hashed

    @Column(nullable = false)
    private String role; // MAIN_ADMIN or SUB_ADMIN

    @Enumerated(EnumType.STRING)
    @Column(name = "admin_type", nullable = false)
    @Builder.Default
    private AdminType adminType = AdminType.SUB_ADMIN;

    @Enumerated(EnumType.STRING)
    @Column(name = "assigned_service")
    private AssignedService assignedService;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false)
    @Builder.Default
    private AdminApprovalStatus approvalStatus = AdminApprovalStatus.PENDING;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Column(nullable = false)
    @Builder.Default
    private boolean verified = false; // default false

    // Plain text fields
    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(name = "profile_photo", length = 500)
    private String profilePhoto;

    @Column(name = "cover_photo", length = 500)
    private String coverPhoto;

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage;

    @Column(length = 50)
    private String city;

    @Column(length = 50)
    private String state;

    @Column(length = 50)
    private String country;

    @Column(name = "mobile_number", nullable = false)
    private String mobileNumber;

    @Column(name = "alternate_mobile_number", nullable = false)
    private String alternateMobileNumber;

    // OTP for email verification
    @Column
    private String otp;

    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;

    // Track remaining OTP attempts (default 3)
    @Column(name = "otp_attempts", nullable = false)
    @Builder.Default
    private int otpAttempts = 3;

    // Block OTP input if exceeded attempts
    @Column(name = "otp_blocked", nullable = false)
    @Builder.Default
    private boolean otpBlocked = false;

    // Track last OTP sent time to control resend
    @Column(name = "last_otp_sent_at")
    private LocalDateTime lastOtpSentAt;

    @Column(name = "failed_password_attempts")
    @Builder.Default
    private Integer failedPasswordAttempts = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
