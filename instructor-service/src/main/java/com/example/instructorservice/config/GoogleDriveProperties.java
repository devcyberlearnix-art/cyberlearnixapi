package com.example.instructorservice.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Getter
@Configuration
public class GoogleDriveProperties {

    @Value("${google.drive.client-id:}")
    private String driveClientId;

    @Value("${google.drive.client-secret:}")
    private String driveClientSecret;

    @Value("${google.client-id:}")
    private String fallbackClientId;

    @Value("${google.client-secret:}")
    private String fallbackClientSecret;

    @Value("${google.refresh-token:}")
    private String refreshToken;

    @Value("${google.folder-id:}")
    private String folderId;

    private String clientId;
    private String clientSecret;

    @PostConstruct
    public void validateProperties() {
        this.clientId = resolveFirstNonBlank(driveClientId, fallbackClientId);
        this.clientSecret = resolveFirstNonBlank(driveClientSecret, fallbackClientSecret);
        this.refreshToken = trimOrEmpty(refreshToken);
        this.folderId = trimOrEmpty(folderId);

        StringBuilder errors = new StringBuilder();

        if (isBlank(clientId)) errors.append("  ✖ google.drive.client-id / google.client-id is MISSING\n");
        if (isBlank(clientSecret)) errors.append("  ✖ google.drive.client-secret / google.client-secret is MISSING\n");
        if (isBlank(refreshToken)) errors.append("  ✖ google.refresh-token is MISSING\n");
        if (isBlank(folderId)) errors.append("  ✖ google.folder-id is MISSING\n");

        if (!errors.isEmpty()) {
            throw new IllegalStateException(
                "Google Drive configuration validation failed in instructor-service: " + errors
            );
        }
        log.info("✅ Google Drive properties validated for instructor-service (dedicatedDriveClient={}).",
                !isBlank(driveClientId));
    }

    private String resolveFirstNonBlank(String primary, String fallback) {
        if (!isBlank(primary)) return primary.trim();
        if (!isBlank(fallback)) return fallback.trim();
        return "";
    }

    private String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
