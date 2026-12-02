package com.example.admin.service.cms;

import com.example.admin.dto.cms.CtaDto;
import com.example.admin.dto.cms.HeroDto;
import com.example.admin.dto.cms.HomepageHeroRequest;
import com.example.admin.dto.cms.HomepageHeroResponse;
import com.example.admin.entity.cms.HomepageHero;
import com.example.admin.entity.cms.HomepageHeroAuditLog;
import com.example.admin.repository.cms.HomepageHeroAuditLogRepository;
import com.example.admin.repository.cms.HomepageHeroRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class HomepageHeroService {

    private final HomepageHeroRepository heroRepository;
    private final HomepageHeroAuditLogRepository auditLogRepository;
    private final CmsLandingPageService landingPageService;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final String REDIS_HERO_CACHE_KEY = "cms:hero:published";
    private static final String REDIS_LANDING_CACHE_KEY = "cms:landing_page:published";
    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    /**
     * Get the active published hero configuration.
     * Guaranteed to return only published, non-deleted, within date-schedule hero.
     * Uses Redis cache for maximum read performance.
     */
    public HomepageHeroResponse getActivePublishedHeroResponse() {
        // 1. Try Redis
        try {
            String cached = redisTemplate.opsForValue().get(REDIS_HERO_CACHE_KEY);
            if (cached != null && !cached.isBlank()) {
                return objectMapper.readValue(cached, HomepageHeroResponse.class);
            }
        } catch (Exception e) {
            log.warn("Redis read failed for {}: {}", REDIS_HERO_CACHE_KEY, e.getMessage());
        }

        // 2. Query DB
        LocalDateTime now = LocalDateTime.now();
        List<HomepageHero> activeList = heroRepository.findActivePublishedHeroes(now);
        HomepageHero activeHero;

        if (!activeList.isEmpty()) {
            activeHero = activeList.get(0);
        } else {
            // Check if any non-deleted hero exists to bootstrap or fallback
            List<HomepageHero> allHeroes = heroRepository.findByIsDeletedFalseOrderByDisplayPriorityDescUpdatedAtDesc();
            if (allHeroes.isEmpty()) {
                log.info("No hero found in database. Initializing default architecture hero...");
                activeHero = bootstrapDefaultHero();
            } else {
                // Return fallback clean hero configuration without publishing unapproved drafts
                return HomepageHeroResponse.fromEntity(createFallbackHero());
            }
        }

        HomepageHeroResponse response = HomepageHeroResponse.fromEntity(activeHero);

        // 3. Cache to Redis
        try {
            redisTemplate.opsForValue().set(REDIS_HERO_CACHE_KEY, objectMapper.writeValueAsString(response), CACHE_TTL);
        } catch (Exception e) {
            log.warn("Redis write failed for {}: {}", REDIS_HERO_CACHE_KEY, e.getMessage());
        }

        return response;
    }

    /**
     * List all heroes for the Admin Dashboard with search and filtering.
     */
    public List<HomepageHeroResponse> listHeroes(String search, String status, Boolean includeDeleted) {
        List<HomepageHero> list;

        if (Boolean.TRUE.equals(includeDeleted)) {
            list = heroRepository.findByIsDeletedTrueOrderByDeletedAtDesc();
        } else if (status != null && !status.isBlank() && !"ALL".equalsIgnoreCase(status)) {
            list = heroRepository.findByStatusAndIsDeletedFalseOrderByDisplayPriorityDescUpdatedAtDesc(status.toUpperCase());
        } else {
            list = heroRepository.findByIsDeletedFalseOrderByDisplayPriorityDescUpdatedAtDesc();
        }

        if (list.isEmpty() && !Boolean.TRUE.equals(includeDeleted)) {
            HomepageHero initial = bootstrapDefaultHero();
            list = List.of(initial);
        }

        // Apply keyword search in-memory across campaign name, heading, and description
        if (search != null && !search.isBlank()) {
            String q = search.toLowerCase().trim();
            list = list.stream()
                    .filter(h -> (h.getCampaignName() != null && h.getCampaignName().toLowerCase().contains(q))
                            || (h.getHeading() != null && h.getHeading().toLowerCase().contains(q))
                            || (h.getDescription() != null && h.getDescription().toLowerCase().contains(q))
                            || (h.getBadgeText() != null && h.getBadgeText().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        return list.stream().map(HomepageHeroResponse::fromEntity).collect(Collectors.toList());
    }

    /**
     * Get hero by ID.
     */
    public HomepageHeroResponse getHeroById(UUID id) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));
        return HomepageHeroResponse.fromEntity(hero);
    }

    /**
     * Create a new Homepage Hero campaign.
     */
    @Transactional
    public HomepageHeroResponse createHero(HomepageHeroRequest request, String adminUser) {
        validateRequest(request);

        HomepageHero hero = HomepageHero.builder()
                .campaignName(request.getCampaignName().trim())
                .badgeText(sanitizeText(request.getBadgeText()))
                .secondaryBadgeText(sanitizeText(request.getSecondaryBadgeText()))
                .heading(sanitizeText(request.getHeading()))
                .headingEmphasis(sanitizeText(request.getHeadingEmphasis()))
                .description(sanitizeText(request.getDescription()))
                .primaryCtaText(sanitizeText(request.getPrimaryCtaText()))
                .primaryCtaUrl(request.getPrimaryCtaUrl() != null ? request.getPrimaryCtaUrl().trim() : "/courses")
                .primaryCtaVisible(request.getPrimaryCtaVisible() != null ? request.getPrimaryCtaVisible() : true)
                .secondaryCtaText(sanitizeText(request.getSecondaryCtaText()))
                .secondaryCtaUrl(request.getSecondaryCtaUrl() != null ? request.getSecondaryCtaUrl().trim() : "/admin/command-center")
                .secondaryCtaVisible(request.getSecondaryCtaVisible() != null ? request.getSecondaryCtaVisible() : true)
                .desktopImageUrl(request.getDesktopImageUrl())
                .mobileImageUrl(request.getMobileImageUrl())
                .searchPlaceholder(sanitizeText(request.getSearchPlaceholder()))
                .searchVisible(request.getSearchVisible() != null ? request.getSearchVisible() : true)
                .textAlignment(request.getTextAlignment() != null ? request.getTextAlignment() : "center")
                .stylingJson(request.getStylingJson())
                .status("DRAFT")
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .displayPriority(request.getDisplayPriority() != null ? request.getDisplayPriority() : 0)
                .isDeleted(false)
                .version(1)
                .createdBy(adminUser)
                .createdAt(LocalDateTime.now())
                .updatedBy(adminUser)
                .updatedAt(LocalDateTime.now())
                .build();

        HomepageHero saved = heroRepository.save(hero);
        logAudit(saved.getId(), "CREATE", adminUser, "Hero campaign created as DRAFT");
        log.info("Created homepage hero campaign '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);

        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Update an existing Homepage Hero configuration.
     */
    @Transactional
    public HomepageHeroResponse updateHero(UUID id, HomepageHeroRequest request, String adminUser) {
        validateRequest(request);

        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));

        if (Boolean.TRUE.equals(hero.getIsDeleted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot update a deleted hero. Please restore it first.");
        }

        hero.setCampaignName(request.getCampaignName().trim());
        hero.setBadgeText(sanitizeText(request.getBadgeText()));
        hero.setSecondaryBadgeText(sanitizeText(request.getSecondaryBadgeText()));
        hero.setHeading(sanitizeText(request.getHeading()));
        hero.setHeadingEmphasis(sanitizeText(request.getHeadingEmphasis()));
        hero.setDescription(sanitizeText(request.getDescription()));
        hero.setPrimaryCtaText(sanitizeText(request.getPrimaryCtaText()));
        hero.setPrimaryCtaUrl(request.getPrimaryCtaUrl() != null ? request.getPrimaryCtaUrl().trim() : "/courses");
        hero.setPrimaryCtaVisible(request.getPrimaryCtaVisible() != null ? request.getPrimaryCtaVisible() : true);
        hero.setSecondaryCtaText(sanitizeText(request.getSecondaryCtaText()));
        hero.setSecondaryCtaUrl(request.getSecondaryCtaUrl() != null ? request.getSecondaryCtaUrl().trim() : "/admin/command-center");
        hero.setSecondaryCtaVisible(request.getSecondaryCtaVisible() != null ? request.getSecondaryCtaVisible() : true);
        hero.setDesktopImageUrl(request.getDesktopImageUrl());
        hero.setMobileImageUrl(request.getMobileImageUrl());
        hero.setSearchPlaceholder(sanitizeText(request.getSearchPlaceholder()));
        hero.setSearchVisible(request.getSearchVisible() != null ? request.getSearchVisible() : true);
        hero.setTextAlignment(request.getTextAlignment() != null ? request.getTextAlignment() : "center");
        hero.setStylingJson(request.getStylingJson());
        hero.setStartDate(request.getStartDate());
        hero.setEndDate(request.getEndDate());
        hero.setDisplayPriority(request.getDisplayPriority() != null ? request.getDisplayPriority() : 0);
        hero.setVersion((hero.getVersion() != null ? hero.getVersion() : 1) + 1);
        hero.setUpdatedBy(adminUser);
        hero.setUpdatedAt(LocalDateTime.now());

        HomepageHero saved = heroRepository.save(hero);
        logAudit(saved.getId(), "UPDATE", adminUser, "Hero configuration updated to version " + saved.getVersion());

        // If the updated hero is the currently published one, evict cache and sync landing page snapshot
        if ("PUBLISHED".equalsIgnoreCase(saved.getStatus())) {
            evictCaches();
            syncLandingPageSnapshots(saved);
        }

        log.info("Updated homepage hero campaign '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);
        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Preview hero by ID.
     */
    public HomepageHeroResponse previewHero(UUID id) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));
        return HomepageHeroResponse.fromEntity(hero);
    }

    /**
     * Publish hero to live production.
     * Enforces single active published hero constraint:
     * Automatically unpublishes (archives) any previously active hero.
     */
    @Transactional
    public HomepageHeroResponse publishHero(UUID id, String adminUser) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));

        if (Boolean.TRUE.equals(hero.getIsDeleted())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot publish a deleted hero. Please restore it first.");
        }

        // Archive all currently published heroes to guarantee zero duplicate active heroes
        List<HomepageHero> currentlyPublished = heroRepository.findByStatusAndIsDeletedFalse("PUBLISHED");
        for (HomepageHero existing : currentlyPublished) {
            if (!existing.getId().equals(hero.getId())) {
                existing.setStatus("ARCHIVED");
                existing.setUpdatedAt(LocalDateTime.now());
                heroRepository.save(existing);
                logAudit(existing.getId(), "ARCHIVE", adminUser, "Archived automatically upon publishing " + hero.getCampaignName());
            }
        }

        hero.setStatus("PUBLISHED");
        hero.setPublishedBy(adminUser);
        hero.setPublishedAt(LocalDateTime.now());
        hero.setUpdatedAt(LocalDateTime.now());
        hero.setUpdatedBy(adminUser);
        HomepageHero saved = heroRepository.save(hero);

        logAudit(saved.getId(), "PUBLISH", adminUser, "Hero campaign published live to production");
        evictCaches();
        syncLandingPageSnapshots(saved);

        log.info("Published homepage hero '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);
        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Unpublish hero (demote to DRAFT).
     */
    @Transactional
    public HomepageHeroResponse unpublishHero(UUID id, String adminUser) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));

        hero.setStatus("DRAFT");
        hero.setUpdatedAt(LocalDateTime.now());
        hero.setUpdatedBy(adminUser);
        HomepageHero saved = heroRepository.save(hero);

        logAudit(saved.getId(), "UNPUBLISH", adminUser, "Hero campaign unpublished (status set to DRAFT)");
        evictCaches();
        syncLandingPageSnapshots(null);

        log.info("Unpublished homepage hero '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);
        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Soft delete hero.
     */
    @Transactional
    public HomepageHeroResponse softDeleteHero(UUID id, String adminUser) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));

        boolean wasPublished = "PUBLISHED".equalsIgnoreCase(hero.getStatus());

        hero.setIsDeleted(true);
        hero.setDeletedAt(LocalDateTime.now());
        hero.setDeletedBy(adminUser);
        hero.setStatus("DRAFT");
        hero.setUpdatedAt(LocalDateTime.now());
        hero.setUpdatedBy(adminUser);
        HomepageHero saved = heroRepository.save(hero);

        logAudit(saved.getId(), "SOFT_DELETE", adminUser, "Hero campaign soft deleted");

        if (wasPublished) {
            evictCaches();
            syncLandingPageSnapshots(null);
        }

        log.info("Soft deleted homepage hero '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);
        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Restore soft deleted hero.
     */
    @Transactional
    public HomepageHeroResponse restoreHero(UUID id, String adminUser) {
        HomepageHero hero = heroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Homepage Hero not found: " + id));

        hero.setIsDeleted(false);
        hero.setDeletedAt(null);
        hero.setDeletedBy(null);
        hero.setStatus("DRAFT");
        hero.setUpdatedAt(LocalDateTime.now());
        hero.setUpdatedBy(adminUser);
        HomepageHero saved = heroRepository.save(hero);

        logAudit(saved.getId(), "RESTORE", adminUser, "Hero campaign restored from trash as DRAFT");
        log.info("Restored homepage hero '{}' ({}) by {}", saved.getCampaignName(), saved.getId(), adminUser);
        return HomepageHeroResponse.fromEntity(saved);
    }

    /**
     * Get audit log history for a specific hero.
     */
    public List<HomepageHeroAuditLog> getAuditHistory(UUID heroId) {
        return auditLogRepository.findByHeroIdOrderByPerformedAtDesc(heroId);
    }

    /**
     * Helper to log audit actions.
     */
    private void logAudit(UUID heroId, String action, String performedBy, String notes) {
        try {
            HomepageHeroAuditLog logEntry = HomepageHeroAuditLog.builder()
                    .heroId(heroId)
                    .action(action)
                    .performedBy(performedBy != null ? performedBy : "ADMIN")
                    .performedAt(LocalDateTime.now())
                    .notes(notes)
                    .build();
            auditLogRepository.save(logEntry);
        } catch (Exception e) {
            log.warn("Failed to write audit log for hero {}: {}", heroId, e.getMessage());
        }
    }

    /**
     * Evict Redis caches to force fresh reads.
     */
    private void evictCaches() {
        try {
            redisTemplate.delete(List.of(REDIS_HERO_CACHE_KEY, REDIS_LANDING_CACHE_KEY));
            log.info("Evicted CMS Redis cache keys: {}, {}", REDIS_HERO_CACHE_KEY, REDIS_LANDING_CACHE_KEY);
        } catch (Exception e) {
            log.warn("Failed to evict Redis caches: {}", e.getMessage());
        }
    }

    /**
     * Synchronize published hero state into landing_pages table for backwards compatibility.
     */
    private void syncLandingPageSnapshots(HomepageHero hero) {
        try {
            HeroDto heroDto = hero != null ? toHeroDto(hero) : toHeroDto(createFallbackHero());
            Map<String, Object> draft = landingPageService.getDraftLandingPage();
            draft.put("hero", heroDto);
            landingPageService.updateDraftLandingPage(draft);

            if (hero != null && "PUBLISHED".equalsIgnoreCase(hero.getStatus())) {
                landingPageService.publishLandingPage("Synced with Homepage Hero Campaign: " + hero.getCampaignName(), hero.getPublishedBy());
            }
        } catch (Exception e) {
            log.warn("Could not sync landing_pages table: {}", e.getMessage());
        }
    }

    public HeroDto toHeroDto(HomepageHero hero) {
        if (hero == null) return HeroDto.builder().build();
        return HeroDto.builder()
                .badgeText(hero.getBadgeText())
                .verificationLabel(hero.getSecondaryBadgeText() != null ? hero.getSecondaryBadgeText() : "Verified Production Track")
                .heading(hero.getHeading())
                .headingEmphasis(hero.getHeadingEmphasis() != null ? hero.getHeadingEmphasis() : "On Real Architecture.")
                .description(hero.getDescription())
                .primaryCta(CtaDto.builder()
                        .label(hero.getPrimaryCtaText() != null ? hero.getPrimaryCtaText() : "Explore Certified Tracks")
                        .destination(hero.getPrimaryCtaUrl() != null ? hero.getPrimaryCtaUrl() : "/courses")
                        .visible(Boolean.TRUE.equals(hero.getPrimaryCtaVisible()))
                        .build())
                .secondaryCta(CtaDto.builder()
                        .label(hero.getSecondaryCtaText() != null ? hero.getSecondaryCtaText() : "Platform Topology")
                        .destination(hero.getSecondaryCtaUrl() != null ? hero.getSecondaryCtaUrl() : "/admin/command-center")
                        .visible(Boolean.TRUE.equals(hero.getSecondaryCtaVisible()))
                        .build())
                .searchPlaceholder(hero.getSearchPlaceholder() != null ? hero.getSearchPlaceholder() : "Search verified topics, microservices, or architectures...")
                .searchVisible(hero.getSearchVisible() != null ? hero.getSearchVisible() : true)
                .textAlignment(hero.getTextAlignment() != null ? hero.getTextAlignment() : "center")
                .backgroundImageUrl(hero.getDesktopImageUrl())
                .mobileImageUrl(hero.getMobileImageUrl())
                .sectionVisible(!"ARCHIVED".equalsIgnoreCase(hero.getStatus()) && !Boolean.TRUE.equals(hero.getIsDeleted()))
                .build();
    }

    private void validateRequest(HomepageHeroRequest req) {
        if (req == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hero request body is required");
        }
        if (req.getCampaignName() == null || req.getCampaignName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Internal campaign name is required");
        }
        if (req.getHeading() == null || req.getHeading().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Main heading is required");
        }
        if (req.getStartDate() != null && req.getEndDate() != null && req.getStartDate().isAfter(req.getEndDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Publication start date cannot be after end date");
        }
    }

    private String sanitizeText(String str) {
        if (str == null) return null;
        // Strip unwanted trailing millisecond timestamp suffixes e.g. 1794026341523
        String cleaned = str.replaceAll("\\s+\\d{10,15}$", "").trim();
        return cleaned;
    }

    private HomepageHero bootstrapDefaultHero() {
        HomepageHero hero = HomepageHero.builder()
                .campaignName("Core Architecture Curriculum 2026")
                .badgeText("Architecture Curriculum")
                .secondaryBadgeText("Verified Production Track")
                .heading("Cloud-Native Resilience & Event Sagas")
                .headingEmphasis("On Real Architecture.")
                .description("Zero synthetic boilerplate. Learn distributed microservices, fullstack design systems, security verification, and cloud-native resilience directly from verified engineering leads.")
                .primaryCtaText("Explore Certified Tracks")
                .primaryCtaUrl("/courses")
                .primaryCtaVisible(true)
                .secondaryCtaText("Platform Topology")
                .secondaryCtaUrl("/admin/command-center")
                .secondaryCtaVisible(true)
                .desktopImageUrl("/api/v1/public/media/8aa26636-5c3c-462b-82ba-18b9544fe9c9_image_2c2e166e.jpg")
                .searchPlaceholder("Search verified topics, microservices, or architectures...")
                .searchVisible(true)
                .textAlignment("center")
                .status("PUBLISHED")
                .displayPriority(10)
                .isDeleted(false)
                .version(1)
                .createdBy("SYSTEM")
                .createdAt(LocalDateTime.now())
                .updatedBy("SYSTEM")
                .updatedAt(LocalDateTime.now())
                .publishedBy("SYSTEM")
                .publishedAt(LocalDateTime.now())
                .build();
        return heroRepository.save(hero);
    }

    private HomepageHero createFallbackHero() {
        return HomepageHero.builder()
                .campaignName("Fallback Hero")
                .badgeText("Architecture Curriculum")
                .secondaryBadgeText("Verified Production Track")
                .heading("Master Production Systems. On Real Architecture.")
                .headingEmphasis("On Real Architecture.")
                .description("Zero synthetic boilerplate. Learn distributed microservices, fullstack design systems, security verification, and cloud-native resilience directly from verified engineering leads.")
                .primaryCtaText("Explore Certified Tracks")
                .primaryCtaUrl("/courses")
                .primaryCtaVisible(true)
                .secondaryCtaText("Platform Topology")
                .secondaryCtaUrl("/admin/command-center")
                .secondaryCtaVisible(true)
                .desktopImageUrl("")
                .searchPlaceholder("Search verified topics, microservices, or architectures...")
                .searchVisible(true)
                .textAlignment("center")
                .status("PUBLISHED")
                .displayPriority(0)
                .isDeleted(false)
                .build();
    }
}

