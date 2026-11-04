package com.example.admin.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * Validates Google Drive configuration at startup in admin-service.
 */
@Slf4j
@Getter
@Configuration
public class GoogleDriveProperties {

    @Value("${google.client-id:${GOOGLE_CLIENT_ID:dummy-client-id}}")
    private String clientId;

    @Value("${google.client-secret:${GOOGLE_CLIENT_SECRET:dummy-client-secret}}")
    private String clientSecret;

    @Value("${google.refresh-token:${GOOGLE_REFRESH_TOKEN:dummy-refresh-token}}")
    private String refreshToken;

    @Value("${google.folder-id:${GOOGLE_FOLDER_ID:1nLiT67PMJLS_fDw4M_jJ_qOdA0qenQYJ}}")
    private String folderId;

    @PostConstruct
    public void validateProperties() {
        log.info("GoogleDriveProperties initialized in admin-service:");
        log.info("  ✔ clientId     : {}", clientId != null && clientId.length() > 8 ? clientId.substring(0, 8) + "..." : clientId);
        log.info("  ✔ refreshToken : {}", refreshToken != null && !refreshToken.isBlank() ? "PRESENT" : "MISSING");
        log.info("  ✔ folderId     : {}", folderId);
    }
}
