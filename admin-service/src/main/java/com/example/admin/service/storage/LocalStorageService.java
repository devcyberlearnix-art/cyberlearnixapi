package com.example.admin.service.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Slf4j
public class LocalStorageService implements StorageService {

    private final Path uploadRoot;
    private final ImageValidationService validationService;

    public LocalStorageService(
            @Value("${app.storage.local.base-dir:uploads/cms}") String baseDir,
            ImageValidationService validationService) {
        this.uploadRoot = Paths.get(baseDir).toAbsolutePath().normalize();
        this.validationService = validationService;

        try {
            if (!Files.exists(uploadRoot)) {
                Files.createDirectories(uploadRoot);
                log.info("Initialized local storage directory at: {}", uploadRoot);
            } else {
                log.info("Using existing local storage directory at: {}", uploadRoot);
            }
        } catch (IOException e) {
            log.error("Failed to initialize storage directory {}: {}", uploadRoot, e.getMessage());
        }
    }

    @Override
    public StoredFile store(MultipartFile file, String subDirectory) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }

        try {
            if (!Files.exists(uploadRoot)) {
                Files.createDirectories(uploadRoot);
            }

            Path canonicalRoot = uploadRoot.toRealPath();

            String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "asset";
            String safeBaseName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
            String storedFileName = UUID.randomUUID() + "_" + safeBaseName;

            Path targetPath = uploadRoot.resolve(storedFileName).normalize();

            // Path Traversal Security Check
            if (!targetPath.toAbsolutePath().normalize().startsWith(canonicalRoot)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file name: path traversal attempt detected");
            }

            try (InputStream is = file.getInputStream()) {
                Files.copy(is, targetPath, StandardCopyOption.REPLACE_EXISTING);
            }

            log.info("Permanently stored asset {} to {}", storedFileName, targetPath);

            String fileUrl = getPublicUrl(storedFileName);

            return StoredFile.builder()
                    .originalFileName(originalName)
                    .storedFileName(storedFileName)
                    .fileUrl(fileUrl)
                    .contentType(file.getContentType())
                    .fileSize(file.getSize())
                    .storageProvider("LOCAL_DOCKER_VOLUME")
                    .build();
        } catch (IOException e) {
            log.error("Failed to store file {}: {}", file.getOriginalFilename(), e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store file on disk: " + e.getMessage());
        }
    }

    @Override
    public boolean delete(String fileUrlOrName) {
        if (fileUrlOrName == null || fileUrlOrName.isBlank()) {
            return false;
        }

        String fileName = extractFileName(fileUrlOrName);
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            log.warn("Blocked unsafe file deletion request: {}", fileUrlOrName);
            return false;
        }

        try {
            Path targetPath = uploadRoot.resolve(fileName).normalize();
            Path canonicalRoot = uploadRoot.toRealPath();

            if (!targetPath.toAbsolutePath().normalize().startsWith(canonicalRoot)) {
                log.warn("Directory traversal prevented during delete: {}", fileUrlOrName);
                return false;
            }

            return Files.deleteIfExists(targetPath);
        } catch (IOException e) {
            log.error("Failed to delete file {}: {}", fileName, e.getMessage());
            return false;
        }
    }

    @Override
    public boolean exists(String fileUrlOrName) {
        if (fileUrlOrName == null || fileUrlOrName.isBlank()) {
            return false;
        }

        String fileName = extractFileName(fileUrlOrName);
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return false;
        }

        Path targetPath = uploadRoot.resolve(fileName).normalize();
        return Files.isRegularFile(targetPath);
    }

    @Override
    public String getPublicUrl(String fileName) {
        return "/api/v1/public/media/" + extractFileName(fileName);
    }

    private String extractFileName(String fileUrlOrName) {
        if (fileUrlOrName.contains("/")) {
            fileUrlOrName = fileUrlOrName.substring(fileUrlOrName.lastIndexOf('/') + 1);
        }
        if (fileUrlOrName.contains("?")) {
            fileUrlOrName = fileUrlOrName.substring(0, fileUrlOrName.indexOf('?'));
        }
        return fileUrlOrName.trim();
    }
}

