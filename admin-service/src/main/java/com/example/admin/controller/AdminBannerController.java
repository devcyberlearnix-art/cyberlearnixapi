package com.example.admin.controller;

import com.example.admin.client.AdminCourseServiceClient;
import com.example.admin.dto.ApiResponse;
import com.example.admin.dto.CourseListResponse;
import com.example.admin.dto.ImageValidationResult;
import com.example.admin.entity.cms.CmsMediaAsset;
import com.example.admin.service.cms.CmsMediaService;
import com.example.admin.service.storage.ImageValidationService;
import com.example.admin.service.storage.StorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Admin Banner Management Controller
 * Integrates with Course Service (Port 8083) via AdminCourseServiceClient
 * All bannerId parameters are Long (from Course Service)
 */
@RestController
@RequestMapping("/api/v1/admin")
public class AdminBannerController {

    private final AdminCourseServiceClient courseServiceClient;
    private final StorageService storageService;
    private final ImageValidationService imageValidationService;
    private final CmsMediaService cmsMediaService;

    public AdminBannerController(
            AdminCourseServiceClient courseServiceClient,
            StorageService storageService,
            ImageValidationService imageValidationService,
            CmsMediaService cmsMediaService) {
        this.courseServiceClient = courseServiceClient;
        this.storageService = storageService;
        this.imageValidationService = imageValidationService;
        this.cmsMediaService = cmsMediaService;
    }

    /**
     * Create banner
     */
    @PostMapping("/banners")
    public CourseListResponse createBanner(@RequestBody Map<String, Object> bannerPayload) {
        if (bannerPayload == null || bannerPayload.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Banner payload is required");
        }
        Map result = courseServiceClient.createBanner(bannerPayload);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Failed to create banner");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner created successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Get all banners
     */
    @GetMapping("/banners")
    public CourseListResponse getAllBanners() {
        List<Map> banners = courseServiceClient.getAllBanners();
        List<Object> dataList = new ArrayList<>(banners);
        return CourseListResponse.builder()
                .success(true)
                .message("Banners retrieved successfully")
                .data(dataList)
                .count(dataList.size())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Get banner by ID
     */
    @GetMapping("/banners/{bannerId}")
    public CourseListResponse getBannerById(@PathVariable Long bannerId) {
        Map banner = courseServiceClient.getBannerById(bannerId);
        if (banner == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner retrieved successfully")
                .data(List.of(banner))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Update banner (full)
     */
    @PutMapping("/banners/{bannerId}")
    public CourseListResponse updateBanner(@PathVariable Long bannerId, @RequestBody Map<String, Object> bannerPayload) {
        if (bannerPayload == null || bannerPayload.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Banner payload is required");
        }
        Map result = courseServiceClient.updateBanner(bannerId, bannerPayload);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found or update failed");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner updated successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Partial update banner
     */
    @PatchMapping("/banners/{bannerId}")
    public CourseListResponse partialUpdateBanner(@PathVariable Long bannerId, @RequestBody Map<String, Object> bannerPayload) {
        if (bannerPayload == null || bannerPayload.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Banner payload is required");
        }
        Map result = courseServiceClient.partialUpdateBanner(bannerId, bannerPayload);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found or update failed");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner updated successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Update banner status
     */
    @PatchMapping("/banners/{bannerId}/status")
    public CourseListResponse updateBannerStatus(@PathVariable Long bannerId, @RequestBody Map<String, Object> statusPayload) {
        if (statusPayload == null || statusPayload.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Status payload is required");
        }
        Map result = courseServiceClient.updateBannerStatus(bannerId, statusPayload);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found or update failed");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner status updated successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Reorder banners
     */
    @PatchMapping("/banners/reorder")
    public CourseListResponse reorderBanners(@RequestBody Map<String, Object> reorderPayload) {
        List<Map> banners = courseServiceClient.reorderBanners(reorderPayload);
        List<Object> dataList = new ArrayList<>(banners);
        return CourseListResponse.builder()
                .success(true)
                .message("Banner order updated successfully")
                .data(dataList)
                .count(dataList.size())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Delete banner
     */
    @DeleteMapping("/banners/{bannerId}")
    public CourseListResponse deleteBanner(@PathVariable Long bannerId) {
        Map result = courseServiceClient.deleteBanner(bannerId);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner deleted successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Get banner analytics
     */
    @GetMapping("/banners/{bannerId}/analytics")
    public CourseListResponse getBannerAnalytics(@PathVariable Long bannerId) {
        Map analytics = courseServiceClient.getBannerAnalytics(bannerId);
        if (analytics == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner analytics retrieved successfully")
                .data(List.of(analytics))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Upload banner image
     */
    @PostMapping("/banners/upload-image")
    public ApiResponse<Map<String, Object>> uploadBannerImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "imageType", defaultValue = "desktop") String imageType,
            Authentication authentication) {
        String adminUser = authentication != null ? authentication.getName() : "ADMIN";
        ImageValidationResult valResult = imageValidationService.validateBannerImage(file);
        if (!valResult.isValid()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, valResult.getErrorMessage());
        }

        CmsMediaAsset asset = cmsMediaService.uploadMedia(file, "Banner " + imageType + " image", adminUser);

        Map<String, Object> data = new HashMap<>();
        data.put("url", asset.getFileUrl());
        data.put("imageUrl", asset.getFileUrl());
        data.put("desktopImageUrl", asset.getFileUrl());
        data.put("mobileImageUrl", asset.getFileUrl());
        data.put("fileName", asset.getFileName());
        data.put("fileSize", asset.getFileSize());
        data.put("mimeType", asset.getMimeType());
        data.put("width", valResult.getWidth());
        data.put("height", valResult.getHeight());

        return new ApiResponse<>(true, "Banner image uploaded successfully", data, LocalDateTime.now().toString());
    }

    /**
     * Validate banner image
     */
    @PostMapping("/banners/validate-image")
    public ApiResponse<Map<String, Object>> validateBannerImage(@RequestParam("file") MultipartFile file) {
        ImageValidationResult valResult = imageValidationService.validateBannerImage(file);
        Map<String, Object> data = new HashMap<>();
        data.put("valid", valResult.isValid());
        if (!valResult.isValid()) {
            data.put("errorMessage", valResult.getErrorMessage());
            return new ApiResponse<>(false, valResult.getErrorMessage(), data, LocalDateTime.now().toString());
        }

        data.put("width", valResult.getWidth());
        data.put("height", valResult.getHeight());
        data.put("aspectRatio", valResult.getAspectRatio());
        data.put("mimeType", valResult.getMimeType());
        data.put("fileSize", valResult.getFileSize());

        return new ApiResponse<>(true, "Banner image is valid (16:9 aspect ratio)", data, LocalDateTime.now().toString());
    }

    /**
     * Get deleted banners
     */
    @GetMapping("/banners/deleted")
    public CourseListResponse getDeletedBanners() {
        List<Map> banners = courseServiceClient.getDeletedBanners();
        List<Object> dataList = new ArrayList<>(banners);
        return CourseListResponse.builder()
                .success(true)
                .message("Deleted banners retrieved successfully")
                .data(dataList)
                .count(dataList.size())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Restore banner
     */
    @PostMapping("/banners/{bannerId}/restore")
    public CourseListResponse restoreBanner(@PathVariable Long bannerId) {
        Map result = courseServiceClient.restoreBanner(bannerId);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner restored successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Get active banners by target type
     */
    @GetMapping("/banners/target/{targetType}")
    public CourseListResponse getActiveBannersByTargetType(@PathVariable String targetType) {
        List<Map> banners = courseServiceClient.getActiveBannersByTargetType(targetType);
        List<Object> dataList = new ArrayList<>(banners);
        return CourseListResponse.builder()
                .success(true)
                .message("Banners retrieved successfully for target type: " + targetType)
                .data(dataList)
                .count(dataList.size())
                .timestamp(LocalDateTime.now().toString())
                .build();
    }

    /**
     * Track banner conversion
     */
    @PostMapping("/banners/{bannerId}/conversion")
    public CourseListResponse trackBannerConversion(@PathVariable Long bannerId) {
        Map result = courseServiceClient.trackBannerConversion(bannerId);
        if (result == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND, "Banner not found");
        }
        return CourseListResponse.builder()
                .success(true)
                .message("Banner conversion tracked successfully")
                .data(List.of(result))
                .count(1)
                .timestamp(LocalDateTime.now().toString())
                .build();
    }
}
