package com.example.admin.service;

import com.google.api.client.http.InputStreamContent;
import com.google.api.client.googleapis.media.MediaHttpUploader;
import com.google.api.services.drive.Drive;
import com.google.api.services.drive.model.File;
import com.google.api.services.drive.model.Permission;
import com.example.admin.config.GoogleDriveProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Collections;

/**
 * Service managing profile and asset file storage in Google Drive for admin-service.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GoogleDriveService {

    private final Drive driveService;
    private final GoogleDriveProperties driveProperties;

    /**
     * Uploads a MultipartFile to Google Drive in the predefined folder.
     * Sets public read permission and returns the direct Google Drive URL.
     */
    public String uploadFile(MultipartFile file) {
        try {
            return uploadBytes(
                file.getBytes(),
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "admin_file",
                file.getContentType() != null ? file.getContentType() : "application/octet-stream"
            );
        } catch (IOException e) {
            log.error("Failed to read upload file bytes: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to upload file to Google Drive: " + e.getMessage(), e);
        }
    }

    /**
     * Uploads raw bytes to Google Drive in the predefined folder.
     */
    public String uploadBytes(byte[] fileBytes, String fileName, String contentType) {
        log.info("Uploading '{}' ({} bytes, type: {}) to Google Drive folder: {}",
                fileName, fileBytes.length, contentType, driveProperties.getFolderId());

        try {
            File fileMetadata = new File();
            fileMetadata.setName(fileName);
            if (driveProperties.getFolderId() != null && !driveProperties.getFolderId().isBlank()) {
                fileMetadata.setParents(Collections.singletonList(driveProperties.getFolderId()));
            }

            InputStreamContent mediaContent = new InputStreamContent(
                    contentType,
                    new ByteArrayInputStream(fileBytes)
            );
            mediaContent.setLength(fileBytes.length);

            Drive.Files.Create createRequest = driveService.files()
                    .create(fileMetadata, mediaContent)
                    .setFields("id, name, mimeType, size");

            MediaHttpUploader uploader = createRequest.getMediaHttpUploader();
            uploader.setDirectUploadEnabled(false);
            uploader.setChunkSize(MediaHttpUploader.MINIMUM_CHUNK_SIZE);

            File uploadedFile = createRequest.execute();
            String fileId = uploadedFile.getId();
            log.info("✅ File uploaded to Google Drive — id={}, name={}", fileId, uploadedFile.getName());

            // Set public read permission
            setPublicReadPermission(fileId);

            return getFileUrl(fileId);
        } catch (Exception e) {
            log.error("❌ Google Drive upload failed for '{}': {}", fileName, e.getMessage(), e);
            throw new RuntimeException("Google Drive upload failed: " + e.getMessage(), e);
        }
    }

    private void setPublicReadPermission(String fileId) {
        try {
            Permission permission = new Permission();
            permission.setType("anyone");
            permission.setRole("reader");

            driveService.permissions().create(fileId, permission).execute();
            log.debug("Public read permission set for Google Drive file: {}", fileId);
        } catch (IOException e) {
            log.warn("Failed to set public permission for Google Drive file {}: {}", fileId, e.getMessage());
        }
    }

    public void deleteFile(String driveFileId) {
        try {
            driveService.files().delete(driveFileId).execute();
            log.info("File deleted from Google Drive: {}", driveFileId);
        } catch (IOException e) {
            log.warn("Failed to delete file from Google Drive: {}", e.getMessage());
        }
    }

    public String getFileUrl(String fileId) {
        return "https://drive.google.com/uc?id=" + fileId;
    }
}

