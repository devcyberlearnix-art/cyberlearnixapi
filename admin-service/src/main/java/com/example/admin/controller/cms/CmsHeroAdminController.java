package com.example.admin.controller.cms;

import com.example.admin.dto.ApiResponse;
import com.example.admin.dto.cms.HeroDto;
import com.example.admin.dto.cms.HomepageHeroRequest;
import com.example.admin.dto.cms.HomepageHeroResponse;
import com.example.admin.dto.cms.VisibilityRequest;
import com.example.admin.entity.cms.CmsMediaAsset;
import com.example.admin.entity.cms.HomepageHeroAuditLog;
import com.example.admin.security.AdminPrincipal;
import com.example.admin.security.AdminSecurityContext;
import com.example.admin.service.AdminPermissionService;
import com.example.admin.service.cms.CmsHeroService;
import com.example.admin.service.cms.CmsMediaService;
import com.example.admin.service.cms.HomepageHeroService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/landing-page/hero")
@RequiredArgsConstructor
@Slf4j
public class CmsHeroAdminController {

    private final HomepageHeroService homepageHeroService;
    private final CmsHeroService legacyHeroService;
    private final CmsMediaService mediaService;
    private final AdminPermissionService adminPermissionService;

    /**
     * List all hero configurations with search and status filtering.
     */
    @GetMapping("/list")
    public ApiResponse<List<HomepageHeroResponse>> listHeroes(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "includeDeleted", defaultValue = "false") Boolean includeDeleted) {
        List<HomepageHeroResponse> heroes = homepageHeroService.listHeroes(search, status, includeDeleted);
        return new ApiResponse<>(true, "Homepage hero configurations retrieved successfully", heroes, LocalDateTime.now().toString());
    }

    /**
     * Get a specific hero configuration by ID.
     */
    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ApiResponse<HomepageHeroResponse> getHeroById(@PathVariable UUID id) {
        HomepageHeroResponse hero = homepageHeroService.getHeroById(id);
        return new ApiResponse<>(true, "Homepage hero retrieved successfully", hero, LocalDateTime.now().toString());
    }

    /**
     * Create a new hero configuration (saved as DRAFT).
     */
    @PostMapping
    public ApiResponse<HomepageHeroResponse> createHero(
            @Valid @RequestBody HomepageHeroRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse created = homepageHeroService.createHero(request, adminEmail);
        return new ApiResponse<>(true, "Homepage hero campaign created successfully", created, LocalDateTime.now().toString());
    }

    /**
     * Update an existing hero configuration.
     */
    @PutMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ApiResponse<HomepageHeroResponse> updateHeroById(
            @PathVariable UUID id,
            @Valid @RequestBody HomepageHeroRequest request,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse updated = homepageHeroService.updateHero(id, request, adminEmail);
        return new ApiResponse<>(true, "Homepage hero updated successfully", updated, LocalDateTime.now().toString());
    }

    /**
     * Preview hero configuration.
     */
    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}/preview")
    public ApiResponse<HomepageHeroResponse> previewHero(@PathVariable UUID id) {
        HomepageHeroResponse preview = homepageHeroService.previewHero(id);
        return new ApiResponse<>(true, "Hero preview configuration retrieved successfully", preview, LocalDateTime.now().toString());
    }

    /**
     * Publish hero configuration live to production.
     * RESTRICTED: Requires MAIN_ADMIN authority.
     */
    @PostMapping("/{id:[0-9a-fA-F\\-]{36}}/publish")
    public ApiResponse<HomepageHeroResponse> publishHero(
            @PathVariable UUID id,
            Authentication authentication) {
        AdminPrincipal principal = AdminSecurityContext.getPrincipal();
        adminPermissionService.requireMainAdmin(principal);

        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse published = homepageHeroService.publishHero(id, adminEmail);
        return new ApiResponse<>(true, "Hero configuration published successfully. Live homepage updated.", published, LocalDateTime.now().toString());
    }

    /**
     * Unpublish hero configuration (reverts to DRAFT).
     * RESTRICTED: Requires MAIN_ADMIN authority.
     */
    @PostMapping("/{id:[0-9a-fA-F\\-]{36}}/unpublish")
    public ApiResponse<HomepageHeroResponse> unpublishHero(
            @PathVariable UUID id,
            Authentication authentication) {
        AdminPrincipal principal = AdminSecurityContext.getPrincipal();
        adminPermissionService.requireMainAdmin(principal);

        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse unpublished = homepageHeroService.unpublishHero(id, adminEmail);
        return new ApiResponse<>(true, "Hero configuration unpublished successfully. Status reverted to DRAFT.", unpublished, LocalDateTime.now().toString());
    }

    /**
     * Soft delete hero configuration.
     * RESTRICTED: Requires MAIN_ADMIN authority.
     */
    @DeleteMapping("/{id:[0-9a-fA-F\\-]{36}}")
    public ApiResponse<HomepageHeroResponse> softDeleteHero(
            @PathVariable UUID id,
            Authentication authentication) {
        AdminPrincipal principal = AdminSecurityContext.getPrincipal();
        adminPermissionService.requireMainAdmin(principal);

        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse deleted = homepageHeroService.softDeleteHero(id, adminEmail);
        return new ApiResponse<>(true, "Hero configuration soft-deleted successfully", deleted, LocalDateTime.now().toString());
    }

    /**
     * Restore soft deleted hero configuration.
     * RESTRICTED: Requires MAIN_ADMIN authority.
     */
    @PostMapping("/{id:[0-9a-fA-F\\-]{36}}/restore")
    public ApiResponse<HomepageHeroResponse> restoreHero(
            @PathVariable UUID id,
            Authentication authentication) {
        AdminPrincipal principal = AdminSecurityContext.getPrincipal();
        adminPermissionService.requireMainAdmin(principal);

        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse restored = homepageHeroService.restoreHero(id, adminEmail);
        return new ApiResponse<>(true, "Hero configuration restored successfully as DRAFT", restored, LocalDateTime.now().toString());
    }

    /**
     * Get audit log history for a specific hero campaign.
     */
    @GetMapping("/{id:[0-9a-fA-F\\-]{36}}/audit")
    public ApiResponse<List<HomepageHeroAuditLog>> getAuditHistory(@PathVariable UUID id) {
        List<HomepageHeroAuditLog> audit = homepageHeroService.getAuditHistory(id);
        return new ApiResponse<>(true, "Hero audit trail retrieved successfully", audit, LocalDateTime.now().toString());
    }

    /**
     * Upload an image for the hero section (desktop or mobile).
     */
    @PostMapping("/image")
    public ApiResponse<Map<String, String>> uploadHeroImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "imageType", defaultValue = "background") String imageType,
            Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        CmsMediaAsset asset = mediaService.uploadMedia(file, "Hero " + imageType + " image", adminEmail);

        return new ApiResponse<>(true, "Hero image uploaded successfully",
                Map.of("url", asset.getFileUrl(), "imageUrl", asset.getFileUrl(), "imageType", imageType),
                LocalDateTime.now().toString());
    }

    /**
     * Backwards-compatible: Get current active hero configuration.
     */
    @GetMapping
    public ApiResponse<?> getHero() {
        HomepageHeroResponse active = homepageHeroService.getActivePublishedHeroResponse();
        return new ApiResponse<>(true, "Hero configuration retrieved successfully", active, LocalDateTime.now().toString());
    }

    /**
     * Backwards-compatible: Update hero configuration.
     */
    @PutMapping
    public ApiResponse<?> updateHero(@RequestBody Map<String, Object> body, Authentication authentication) {
        String adminEmail = authentication != null ? authentication.getName() : "ADMIN";
        HomepageHeroResponse active = homepageHeroService.getActivePublishedHeroResponse();
        if (active != null && active.getId() != null) {
            HomepageHeroRequest request = HomepageHeroRequest.builder()
                    .campaignName(body.containsKey("campaignName") ? String.valueOf(body.get("campaignName")) : active.getCampaignName())
                    .badgeText(extractString(body, "badgeText", extractNested(body, "badge", "text")))
                    .secondaryBadgeText(extractString(body, "secondaryBadgeText", extractNested(body, "verificationLabel", "text")))
                    .heading(extractString(body, "heading", extractNested(body, "heading", "text")))
                    .headingEmphasis(extractString(body, "headingEmphasis", extractNested(body, "heading", "emphasisText")))
                    .description(extractString(body, "description", extractNested(body, "description", "text")))
                    .primaryCtaText(extractString(body, "primaryCtaText", extractNested(body, "primaryCta", "label")))
                    .primaryCtaUrl(extractString(body, "primaryCtaUrl", extractNested(body, "primaryCta", "destination")))
                    .secondaryCtaText(extractString(body, "secondaryCtaText", extractNested(body, "secondaryCta", "label")))
                    .secondaryCtaUrl(extractString(body, "secondaryCtaUrl", extractNested(body, "secondaryCta", "destination")))
                    .desktopImageUrl(extractString(body, "desktopImageUrl", extractNested(body, "appearance", "backgroundImageUrl")))
                    .searchPlaceholder(extractString(body, "searchPlaceholder", extractNested(body, "search", "placeholder")))
                    .textAlignment(extractString(body, "textAlignment", extractNested(body, "appearance", "textAlignment")))
                    .build();
            if (request.getCampaignName() == null || request.getCampaignName().isBlank()) {
                request.setCampaignName("Core Architecture Curriculum");
            }
            if (request.getHeading() == null || request.getHeading().isBlank()) {
                request.setHeading(active.getHeading());
            }
            HomepageHeroResponse updated = homepageHeroService.updateHero(active.getId(), request, adminEmail);
            return new ApiResponse<>(true, "Hero configuration updated successfully", updated, LocalDateTime.now().toString());
        }
        return new ApiResponse<>(true, "Hero configuration updated", legacyHeroService.getHero(), LocalDateTime.now().toString());
    }

    /**
     * Backwards-compatible: Set hero section visibility.
     */
    @PatchMapping("/status")
    public ApiResponse<HeroDto> setHeroVisibility(@RequestBody VisibilityRequest request) {
        boolean visible = request != null && Boolean.TRUE.equals(request.getIsVisible());
        return new ApiResponse<>(true, "Hero visibility updated successfully", legacyHeroService.setHeroVisibility(visible), LocalDateTime.now().toString());
    }

    private String extractString(Map<String, Object> map, String key, String fallback) {
        if (map.containsKey(key) && map.get(key) != null) {
            Object v = map.get(key);
            if (v instanceof String s && !s.isBlank()) return s;
        }
        return fallback;
    }

    private String extractNested(Map<String, Object> map, String parentKey, String childKey) {
        if (map.containsKey(parentKey) && map.get(parentKey) instanceof Map m) {
            Object val = m.get(childKey);
            return val != null ? String.valueOf(val) : null;
        }
        return null;
    }
}
