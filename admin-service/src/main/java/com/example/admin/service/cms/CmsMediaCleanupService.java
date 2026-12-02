package com.example.admin.service.cms;

import com.example.admin.client.AdminCourseServiceClient;
import com.example.admin.entity.cms.*;
import com.example.admin.repository.cms.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Slf4j
public class CmsMediaCleanupService {

    private static final String UPLOAD_DIR_PATH = "uploads/cms";
    private static final Pattern MEDIA_FILENAME_PATTERN = Pattern.compile("(?i)[a-f0-9\\-_]+_[a-z0-9._\\-]+\\.(png|jpe?g|webp|gif|svg)");

    private final CmsMediaAssetRepository mediaAssetRepository;
    private final LandingPageRepository landingPageRepository;
    private final LandingPageRevisionRepository revisionRepository;
    private final CmsTestimonialRepository testimonialRepository;
    private final CmsLearningPathRepository learningPathRepository;
    private final CmsSiteSettingRepository siteSettingRepository;
    private final CmsSectionRepository sectionRepository;
    private final CmsSeoMetadataRepository seoMetadataRepository;
    private final CmsNavigationItemRepository navigationItemRepository;
    private final CmsFooterLinkRepository footerLinkRepository;
    private final CmsFaqRepository faqRepository;
    private final HomepageHeroRepository homepageHeroRepository;
    private final AdminCourseServiceClient courseServiceClient;

    /**
     * Clean up orphaned media files from uploads/cms directory.
     *
     * @param dryRun if true, only identify candidates without deleting.
     * @param retentionHours files modified within this window are protected and will never be deleted.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> cleanupOrphans(boolean dryRun, int retentionHours) {
        log.info("Starting CMS media cleanup: dryRun={}, retentionHours={}", dryRun, retentionHours);

        if (retentionHours < 0) {
            retentionHours = 0;
        }

        long retentionThresholdMillis = System.currentTimeMillis() - ((long) retentionHours * 3600 * 1000L);
        Set<String> activeFileReferences = collectActiveMediaReferences();

        Path uploadRoot = Paths.get(UPLOAD_DIR_PATH);
        if (!Files.exists(uploadRoot)) {
            return Map.of(
                    "dryRun", dryRun,
                    "retentionHours", retentionHours,
                    "totalFilesScanned", 0,
                    "activeReferencesCount", activeFileReferences.size(),
                    "orphansIdentified", 0,
                    "orphansDeleted", 0,
                    "bytesReclaimed", 0L,
                    "orphanFiles", List.of(),
                    "timestamp", LocalDateTime.now().toString()
            );
        }

        Path canonicalUploadRoot;
        try {
            canonicalUploadRoot = uploadRoot.toRealPath();
        } catch (IOException e) {
            canonicalUploadRoot = uploadRoot.toAbsolutePath().normalize();
        }

        int scannedCount = 0;
        int protectedCount = 0;
        long bytesReclaimed = 0;
        List<Map<String, Object>> orphanDetails = new ArrayList<>();
        List<Path> filesToDelete = new ArrayList<>();

        try (Stream<Path> stream = Files.list(uploadRoot)) {
            List<Path> files = stream.filter(Files::isRegularFile).toList();
            scannedCount = files.size();

            for (Path file : files) {
                try {
                    // Path Traversal Security Verification
                    Path realPath = file.toRealPath();
                    if (!realPath.startsWith(canonicalUploadRoot)) {
                        log.warn("Path traversal violation detected for file: {}", file);
                        continue;
                    }

                    String fileName = file.getFileName().toString();
                    long lastModifiedMillis = Files.getLastModifiedTime(file).toMillis();
                    long fileSize = Files.size(file);

                    // Retention Window Guard: Never touch files newer than retention threshold
                    if (lastModifiedMillis > retentionThresholdMillis) {
                        protectedCount++;
                        continue;
                    }

                    // Check if file is referenced anywhere in CMS or course banners
                    if (!activeFileReferences.contains(fileName.toLowerCase())) {
                        Map<String, Object> orphanInfo = new LinkedHashMap<>();
                        orphanInfo.put("fileName", fileName);
                        orphanInfo.put("fileSize", fileSize);
                        orphanInfo.put("lastModified", LocalDateTime.ofInstant(Instant.ofEpochMilli(lastModifiedMillis), ZoneId.systemDefault()).toString());
                        orphanInfo.put("deleted", !dryRun);

                        orphanDetails.add(orphanInfo);
                        bytesReclaimed += fileSize;

                        if (!dryRun) {
                            filesToDelete.add(file);
                        }
                    }
                } catch (Exception ex) {
                    log.error("Error inspecting file {}: {}", file, ex.getMessage());
                }
            }
        } catch (IOException e) {
            log.error("Failed to list upload root directory: {}", e.getMessage(), e);
        }

        // Perform actual deletions if not dryRun
        int deletedCount = 0;
        if (!dryRun && !filesToDelete.isEmpty()) {
            // Concurrency Safe Recheck Guard:
            // Re-fetch active media references immediately prior to file removal
            Set<String> recheckReferences = collectActiveMediaReferences();

            for (Path orphan : filesToDelete) {
                try {
                    String fileName = orphan.getFileName().toString();
                    if (!isSafeFileName(fileName)) {
                        log.warn("Rejected unsafe file path during deletion: {}", fileName);
                        continue;
                    }

                    if (recheckReferences.contains(fileName.toLowerCase())) {
                        log.info("Concurrent reference detected for {}; skipping deletion", fileName);
                        continue;
                    }

                    Path realPath = orphan.toRealPath();
                    if (!realPath.startsWith(canonicalUploadRoot)) {
                        log.error("Security violation: Attempted deletion outside canonical upload root: {}", orphan);
                        continue;
                    }

                    long currentModified = Files.getLastModifiedTime(orphan).toMillis();
                    if (currentModified > retentionThresholdMillis) {
                        log.info("File {} was updated recently; skipping deletion", fileName);
                        continue;
                    }

                    if (Files.deleteIfExists(orphan)) {
                        deletedCount++;
                        log.info("Deleted orphaned media file: {}", fileName);
                    }
                } catch (IOException e) {
                    log.error("Failed to delete orphan file {}: {}", orphan, e.getMessage());
                }
            }
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("dryRun", dryRun);
        report.put("retentionHours", retentionHours);
        report.put("totalFilesScanned", scannedCount);
        report.put("activeReferencesCount", activeFileReferences.size());
        report.put("retentionProtectedCount", protectedCount);
        report.put("orphansIdentified", orphanDetails.size());
        report.put("orphansDeleted", deletedCount);
        report.put("bytesReclaimed", bytesReclaimed);
        report.put("orphanFiles", orphanDetails);
        report.put("timestamp", LocalDateTime.now().toString());

        log.info("Completed CMS media cleanup: scanned={}, identified={}, deleted={}, bytesReclaimed={}",
                scannedCount, orphanDetails.size(), deletedCount, bytesReclaimed);

        return report;
    }

    /**
     * Inspect all database tables and external banner services to collect white-listed active filenames.
     */
    private Set<String> collectActiveMediaReferences() {
        Set<String> references = new HashSet<>();

        // 1. CmsMediaAsset table
        try {
            List<CmsMediaAsset> assets = mediaAssetRepository.findAll();
            for (CmsMediaAsset asset : assets) {
                if (asset.getFileUrl() != null) {
                    extractFileNamesFromText(asset.getFileUrl(), references);
                }
                if (asset.getFileName() != null) {
                    extractFileNamesFromText(asset.getFileName(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsMediaAsset: {}", e.getMessage());
        }

        // 1b. Homepage Heroes (desktop & mobile images)
        try {
            List<HomepageHero> heroes = homepageHeroRepository.findAll();
            for (HomepageHero hero : heroes) {
                if (hero.getDesktopImageUrl() != null) {
                    extractFileNamesFromText(hero.getDesktopImageUrl(), references);
                }
                if (hero.getMobileImageUrl() != null) {
                    extractFileNamesFromText(hero.getMobileImageUrl(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from HomepageHero: {}", e.getMessage());
        }

        // 2. Landing pages snapshots (draft & published)
        try {
            List<LandingPage> pages = landingPageRepository.findAll();
            for (LandingPage page : pages) {
                if (page.getDraftSnapshot() != null) {
                    extractFileNamesFromText(page.getDraftSnapshot(), references);
                }
                if (page.getPublishedSnapshot() != null) {
                    extractFileNamesFromText(page.getPublishedSnapshot(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from LandingPage: {}", e.getMessage());
        }

        // 3. Landing page revisions
        try {
            List<LandingPageRevision> revisions = revisionRepository.findAll();
            for (LandingPageRevision rev : revisions) {
                if (rev.getSnapshotData() != null) {
                    extractFileNamesFromText(rev.getSnapshotData(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from LandingPageRevision: {}", e.getMessage());
        }

        // 4. Testimonials (avatars)
        try {
            List<CmsTestimonial> testimonials = testimonialRepository.findAll();
            for (CmsTestimonial t : testimonials) {
                if (t.getAvatarUrl() != null) {
                    extractFileNamesFromText(t.getAvatarUrl(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsTestimonial: {}", e.getMessage());
        }

        // 5. Learning paths
        try {
            List<CmsLearningPath> paths = learningPathRepository.findAll();
            for (CmsLearningPath p : paths) {
                if (p.getIcon() != null) {
                    extractFileNamesFromText(p.getIcon(), references);
                }
                if (p.getDestination() != null) {
                    extractFileNamesFromText(p.getDestination(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsLearningPath: {}", e.getMessage());
        }

        // 6. External Course Service Banners
        try {
            List<Map> banners = courseServiceClient.getAllBanners();
            if (banners != null) {
                for (Map b : banners) {
                    Object img = b.get("imageUrl");
                    if (img != null) extractFileNamesFromText(img.toString(), references);
                    Object mobileImg = b.get("mobileImageUrl");
                    if (mobileImg != null) extractFileNamesFromText(mobileImg.toString(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CourseServiceClient banners: {}", e.getMessage());
        }

        // 7. Site Settings (logo, favicon, hero background, etc.)
        try {
            List<CmsSiteSetting> settings = siteSettingRepository.findAll();
            for (CmsSiteSetting s : settings) {
                if (s.getSettingValue() != null) {
                    extractFileNamesFromText(s.getSettingValue(), references);
                }
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsSiteSetting: {}", e.getMessage());
        }

        // 8. Custom CMS Sections (content_json)
        try {
            List<CmsSection> sections = sectionRepository.findAll();
            for (CmsSection sec : sections) {
                if (sec.getContentJson() != null) extractFileNamesFromText(sec.getContentJson(), references);
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsSection: {}", e.getMessage());
        }

        // 9. SEO Metadata (og_image)
        try {
            List<CmsSeoMetadata> seoList = seoMetadataRepository.findAll();
            for (CmsSeoMetadata seo : seoList) {
                if (seo.getOgImage() != null) extractFileNamesFromText(seo.getOgImage(), references);
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsSeoMetadata: {}", e.getMessage());
        }

        // 10. Navigation and Footer Links
        try {
            List<CmsNavigationItem> navs = navigationItemRepository.findAll();
            for (CmsNavigationItem n : navs) {
                if (n.getDestination() != null) extractFileNamesFromText(n.getDestination(), references);
            }
            List<CmsFooterLink> footers = footerLinkRepository.findAll();
            for (CmsFooterLink f : footers) {
                if (f.getDestination() != null) extractFileNamesFromText(f.getDestination(), references);
            }
        } catch (Exception e) {
            log.warn("Error collecting references from Navigation/Footer: {}", e.getMessage());
        }

        // 11. Platform FAQs
        try {
            List<CmsFaq> faqs = faqRepository.findAll();
            for (CmsFaq faq : faqs) {
                if (faq.getQuestion() != null) extractFileNamesFromText(faq.getQuestion(), references);
                if (faq.getAnswer() != null) extractFileNamesFromText(faq.getAnswer(), references);
            }
        } catch (Exception e) {
            log.warn("Error collecting references from CmsFaq: {}", e.getMessage());
        }

        return references;
    }

    public boolean isSafeFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) return false;
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\") || fileName.contains("\0")) {
            return false;
        }
        return true;
    }

    private void extractFileNamesFromText(String text, Set<String> targetSet) {
        if (text == null || text.isBlank()) return;

        // If it's a URL or path, get trailing basename
        if (text.contains("/")) {
            String basename = text.substring(text.lastIndexOf('/') + 1);
            if (basename.contains("?")) {
                basename = basename.substring(0, basename.indexOf('?'));
            }
            if (!basename.isBlank()) {
                targetSet.add(basename.trim().toLowerCase());
            }
        }

        // Also regex match any embedded filenames in json payloads
        Matcher matcher = MEDIA_FILENAME_PATTERN.matcher(text);
        while (matcher.find()) {
            targetSet.add(matcher.group().toLowerCase());
        }
    }
}

