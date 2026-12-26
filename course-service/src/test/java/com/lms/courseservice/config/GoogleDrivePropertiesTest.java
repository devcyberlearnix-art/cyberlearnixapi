package com.lms.courseservice.config;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class GoogleDrivePropertiesTest {

    @Test
    void prefersDedicatedDriveClientOverFallbackClient() {
        GoogleDriveProperties props = new GoogleDriveProperties();
        ReflectionTestUtils.setField(props, "driveClientId", "  drive-client-id-123  ");
        ReflectionTestUtils.setField(props, "driveClientSecret", "  drive-secret-456  ");
        ReflectionTestUtils.setField(props, "fallbackClientId", "login-client-id");
        ReflectionTestUtils.setField(props, "fallbackClientSecret", "login-secret");
        ReflectionTestUtils.setField(props, "refreshToken", "  refresh-token-789  ");
        ReflectionTestUtils.setField(props, "folderId", "  folder-abc  ");

        props.validateProperties();

        assertEquals("drive-client-id-123", props.getClientId());
        assertEquals("drive-secret-456", props.getClientSecret());
        assertEquals("refresh-token-789", props.getRefreshToken());
        assertEquals("folder-abc", props.getFolderId());
    }

    @Test
    void fallsBackToGenericGoogleClientWhenDriveClientBlank() {
        GoogleDriveProperties props = new GoogleDriveProperties();
        ReflectionTestUtils.setField(props, "driveClientId", "   ");
        ReflectionTestUtils.setField(props, "driveClientSecret", "");
        ReflectionTestUtils.setField(props, "fallbackClientId", "fallback-client-id");
        ReflectionTestUtils.setField(props, "fallbackClientSecret", "fallback-secret");
        ReflectionTestUtils.setField(props, "refreshToken", "refresh-token");
        ReflectionTestUtils.setField(props, "folderId", "folder-id");

        props.validateProperties();

        assertEquals("fallback-client-id", props.getClientId());
        assertEquals("fallback-secret", props.getClientSecret());
    }

    @Test
    void throwsWhenRequiredPropertiesMissing() {
        GoogleDriveProperties props = new GoogleDriveProperties();
        ReflectionTestUtils.setField(props, "driveClientId", "");
        ReflectionTestUtils.setField(props, "fallbackClientId", "");
        ReflectionTestUtils.setField(props, "driveClientSecret", "");
        ReflectionTestUtils.setField(props, "fallbackClientSecret", "");
        ReflectionTestUtils.setField(props, "refreshToken", "");
        ReflectionTestUtils.setField(props, "folderId", "");

        assertThrows(IllegalStateException.class, props::validateProperties);
    }
}
