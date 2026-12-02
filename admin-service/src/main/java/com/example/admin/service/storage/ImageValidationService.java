package com.example.admin.service.storage;

import com.example.admin.dto.ImageValidationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

@Service
@Slf4j
public class ImageValidationService {

    public static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("jpg", "jpeg", "png", "webp", "gif", "svg");

    /**
     * General image validation (for hero CMS, general media).
     */
    public ImageValidationResult validateGeneralImage(MultipartFile file) {
        return validate(file, false);
    }

    /**
     * Strict banner validation enforcing 16:9 aspect ratio and minimum dimensions.
     */
    public ImageValidationResult validateBannerImage(MultipartFile file) {
        return validate(file, true);
    }

    private ImageValidationResult validate(MultipartFile file, boolean enforceBannerAspectRatio) {
        if (file == null || file.isEmpty()) {
            return ImageValidationResult.builder()
                    .valid(false)
                    .errorMessage("File is required and cannot be empty")
                    .build();
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            return ImageValidationResult.builder()
                    .valid(false)
                    .errorMessage("File size exceeds 5MB limit")
                    .fileSize(file.getSize())
                    .build();
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase(Locale.ROOT) : "";
        String extension = "";
        int dotIdx = originalName.lastIndexOf('.');
        if (dotIdx > 0 && dotIdx < originalName.length() - 1) {
            extension = originalName.substring(dotIdx + 1);
        }

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            return ImageValidationResult.builder()
                    .valid(false)
                    .errorMessage("Unsupported file extension. Allowed: JPG, PNG, WebP, GIF, SVG")
                    .build();
        }

        byte[] headerBytes = new byte[32];
        try (InputStream is = file.getInputStream()) {
            int read = is.read(headerBytes);
            if (read < 4) {
                return ImageValidationResult.builder()
                        .valid(false)
                        .errorMessage("Corrupted image file: unable to read header")
                        .build();
            }
        } catch (IOException e) {
            log.error("Failed to read header of uploaded file: {}", e.getMessage());
            return ImageValidationResult.builder()
                    .valid(false)
                    .errorMessage("Failed to read file content")
                    .build();
        }

        String detectedMimeType = detectMimeTypeFromMagicBytes(headerBytes, file);
        if (detectedMimeType == null) {
            return ImageValidationResult.builder()
                    .valid(false)
                    .errorMessage("Security rejection: file content signature does not match any allowed image format")
                    .build();
        }

        int width = 0;
        int height = 0;
        if (!"image/svg+xml".equals(detectedMimeType)) {
            try {
                BufferedImage image = ImageIO.read(file.getInputStream());
                if (image != null) {
                    width = image.getWidth();
                    height = image.getHeight();
                } else if (!"image/webp".equals(detectedMimeType)) {
                    return ImageValidationResult.builder()
                            .valid(false)
                            .errorMessage("Failed to decode image: corrupted or invalid image stream")
                            .build();
                }
            } catch (Exception e) {
                log.warn("ImageIO could not parse dimensions for {}: {}", originalName, e.getMessage());
            }
        }

        // Aspect ratio check for banners (16:9 with tolerance)
        String aspectRatioStr = "Custom";
        if (width > 0 && height > 0) {
            double ratio = (double) width / height;
            double target16x9 = 16.0 / 9.0; // ~1.7778
            boolean is16x9 = Math.abs(ratio - target16x9) <= 0.08;

            if (is16x9) {
                aspectRatioStr = "16:9";
            } else {
                aspectRatioStr = String.format(Locale.ROOT, "%.2f:1", ratio);
            }

            if (enforceBannerAspectRatio) {
                if (width < 800 || height < 450) {
                    return ImageValidationResult.builder()
                            .valid(false)
                            .errorMessage("Banner image must be at least 800×450 resolution. Provided: " + width + "×" + height)
                            .width(width)
                            .height(height)
                            .aspectRatio(aspectRatioStr)
                            .mimeType(detectedMimeType)
                            .fileSize(file.getSize())
                            .build();
                }

                if (!is16x9) {
                    return ImageValidationResult.builder()
                            .valid(false)
                            .errorMessage("Banner image must have a 16:9 aspect ratio (e.g., 1920×1080, 1280×720, 800×450). Current ratio: " + aspectRatioStr)
                            .width(width)
                            .height(height)
                            .aspectRatio(aspectRatioStr)
                            .mimeType(detectedMimeType)
                            .fileSize(file.getSize())
                            .build();
                }
            }
        }

        return ImageValidationResult.builder()
                .valid(true)
                .errorMessage(null)
                .width(width > 0 ? width : null)
                .height(height > 0 ? height : null)
                .aspectRatio(aspectRatioStr)
                .mimeType(detectedMimeType)
                .fileSize(file.getSize())
                .build();
    }

    /**
     * Inspect file magic bytes.
     */
    public String detectMimeTypeFromMagicBytes(byte[] bytes, MultipartFile file) {
        if (bytes == null || bytes.length < 4) return null;

        // JPEG: FF D8 FF
        if ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xD8 && (bytes[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (bytes.length >= 8 &&
                (bytes[0] & 0xFF) == 0x89 && (bytes[1] & 0xFF) == 0x50 &&
                (bytes[2] & 0xFF) == 0x4E && (bytes[3] & 0xFF) == 0x47 &&
                (bytes[4] & 0xFF) == 0x0D && (bytes[5] & 0xFF) == 0x0A &&
                (bytes[6] & 0xFF) == 0x1A && (bytes[7] & 0xFF) == 0x0A) {
            return "image/png";
        }

        // GIF: 47 49 46 38 (GIF8)
        if (bytes[0] == 'G' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == '8') {
            return "image/gif";
        }

        // WebP: RIFF ... WEBP
        if (bytes.length >= 12 &&
                bytes[0] == 'R' && bytes[1] == 'I' && bytes[2] == 'F' && bytes[3] == 'F' &&
                bytes[8] == 'W' && bytes[9] == 'E' && bytes[10] == 'B' && bytes[11] == 'P') {
            return "image/webp";
        }

        // SVG: XML or <svg
        try {
            byte[] preview = new byte[Math.min(512, (int) file.getSize())];
            try (InputStream is = file.getInputStream()) {
                is.read(preview);
            }
            String content = new String(preview, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
            if (content.contains("<svg") || (content.contains("<?xml") && content.contains("<svg"))) {
                return "image/svg+xml";
            }
        } catch (Exception ignored) {
        }

        return null;
    }
}

