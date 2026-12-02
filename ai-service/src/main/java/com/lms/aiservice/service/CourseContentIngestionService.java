package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsAssignmentClient;
import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.client.LmsQuizClient;
import com.lms.aiservice.dto.DownstreamCourse;
import com.lms.aiservice.dto.IngestCourseResponse;
import com.lms.aiservice.entity.AiContentChunk;
import com.lms.aiservice.entity.AiContentDocument;
import com.lms.aiservice.entity.AiIngestionJob;
import com.lms.aiservice.repository.AiContentChunkRepository;
import com.lms.aiservice.repository.AiContentDocumentRepository;
import com.lms.aiservice.repository.AiIngestionJobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseContentIngestionService {

    private final LmsCourseClient courseClient;
    private final ChunkingService chunkingService;
    private final TextExtractionService textExtractionService;
    private final AiContentDocumentRepository documentRepository;
    private final AiContentChunkRepository chunkRepository;
    private final AiIngestionJobRepository ingestionJobRepository;

    @Transactional
    public IngestCourseResponse ingestCourseContent(Long courseId, String bearerToken) {
        log.info("Starting course content ingestion for courseId: {}", courseId);

        AiIngestionJob job = AiIngestionJob.builder()
                .courseId(courseId)
                .status("RUNNING")
                .chunksIngested(0)
                .build();
        job = ingestionJobRepository.save(job);

        try {
            Optional<DownstreamCourse> courseOpt = courseClient.getCourseDetails(courseId, bearerToken);
            if (courseOpt.isEmpty()) {
                job.setStatus("FAILED");
                job.setErrorMessage("Course " + courseId + " not found or unavailable");
                job.setCompletedAt(LocalDateTime.now());
                ingestionJobRepository.save(job);
                return IngestCourseResponse.builder()
                        .courseId(courseId)
                        .status("FAILED")
                        .message("Course not found in LMS catalog")
                        .timestamp(LocalDateTime.now())
                        .build();
            }

            DownstreamCourse course = courseOpt.get();
            String courseTitle = course.getTitle() != null ? course.getTitle() : "Course " + courseId;
            int totalDocuments = 0;
            int totalChunks = 0;

            // 1. Ingest Course Overview / Description
            String courseDesc = course.getDescription();
            if (courseDesc != null && !courseDesc.isBlank()) {
                String sourceRef = String.format("Course: %s | Overview", courseTitle);
                int chunks = processDocument(courseId, null, null, "Course Overview",
                        "COURSE_OVERVIEW", courseDesc, sourceRef);
                totalDocuments++;
                totalChunks += chunks;
            }

            // 2. Ingest Sections & Lectures
            List<Map<String, Object>> sections = courseClient.getCourseSections(courseId, bearerToken);
            for (Map<String, Object> section : sections) {
                Long sectionId = getLong(section, "id");
                String sectionTitle = getString(section, "title", "Section " + sectionId);
                String sectionDesc = getString(section, "description", "");

                if (!sectionDesc.isBlank()) {
                    String sourceRef = String.format("Course: %s | Section: %s", courseTitle, sectionTitle);
                    int chunks = processDocument(courseId, sectionId, null, sectionTitle + " Overview",
                            "SECTION_OVERVIEW", sectionDesc, sourceRef);
                    totalDocuments++;
                    totalChunks += chunks;
                }

                // Ingest Section Lectures
                List<Map<String, Object>> lectures = courseClient.getSectionLectures(sectionId, bearerToken);
                for (Map<String, Object> lecSummary : lectures) {
                    Long lectureId = getLong(lecSummary, "id");
                    String lectureTitle = getString(lecSummary, "title", "Lecture " + lectureId);
                    String lectureDesc = getString(lecSummary, "description", "");

                    // Detailed lecture content if available
                    Optional<Map<String, Object>> detailOpt = courseClient.getLectureDetails(lectureId, bearerToken);
                    Map<String, Object> lectureData = detailOpt.orElse(lecSummary);

                    StringBuilder lectureContent = new StringBuilder();
                    if (!lectureDesc.isBlank()) {
                        lectureContent.append(lectureDesc).append("\n\n");
                    }

                    String content = getString(lectureData, "content", "");
                    if (!content.isBlank()) {
                        lectureContent.append(content).append("\n\n");
                    }

                    String resources = getString(lectureData, "resources", "");
                    if (!resources.isBlank()) {
                        lectureContent.append("Resources: ").append(resources).append("\n");
                    }

                    if (lectureContent.length() > 0) {
                        String sourceRef = String.format("Course: %s | Section: %s | Lecture: %s",
                                courseTitle, sectionTitle, lectureTitle);
                        int chunks = processDocument(courseId, sectionId, lectureId, lectureTitle,
                                "LECTURE_CONTENT", lectureContent.toString(), sourceRef);
                        totalDocuments++;
                        totalChunks += chunks;
                    }
                }
            }

            job.setStatus("COMPLETED");
            job.setChunksIngested(totalChunks);
            job.setCompletedAt(LocalDateTime.now());
            ingestionJobRepository.save(job);

            log.info("Completed ingestion for course {}: {} documents, {} chunks", courseId, totalDocuments, totalChunks);

            return IngestCourseResponse.builder()
                    .courseId(courseId)
                    .status("COMPLETED")
                    .documentsIngested(totalDocuments)
                    .chunksIngested(totalChunks)
                    .message("Course content successfully ingested into vector store")
                    .timestamp(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Course ingestion failed for course {}: {}", courseId, e.getMessage(), e);
            job.setStatus("FAILED");
            job.setErrorMessage(e.getMessage());
            job.setCompletedAt(LocalDateTime.now());
            ingestionJobRepository.save(job);

            return IngestCourseResponse.builder()
                    .courseId(courseId)
                    .status("FAILED")
                    .message("Failed to ingest course content: " + e.getMessage())
                    .timestamp(LocalDateTime.now())
                    .build();
        }
    }

    private int processDocument(Long courseId, Long sectionId, Long lectureId, String title,
                               String contentType, String rawContent, String sourceReference) {
        String cleaned = textExtractionService.cleanText(rawContent);
        if (cleaned.isBlank()) return 0;

        String hash = computeSha256(cleaned);

        Optional<AiContentDocument> existing = documentRepository.findByCourseIdAndContentHash(courseId, hash);
        if (existing.isPresent()) {
            log.debug("Document '{}' with hash {} already exists for course {}, skipping re-indexing", title, hash, courseId);
            return existing.get().getChunks().size();
        }

        AiContentDocument document = AiContentDocument.builder()
                .courseId(courseId)
                .sectionId(sectionId)
                .lectureId(lectureId)
                .title(title)
                .contentType(contentType)
                .contentHash(hash)
                .publicationStatus("PUBLISHED")
                .build();
        document = documentRepository.saveAndFlush(document);

        List<AiContentChunk> chunks = chunkingService.createChunks(document, cleaned, sourceReference);
        chunkRepository.saveAllWithVector(chunks);
        return chunks.size();
    }

    private String computeSha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            return UUID.randomUUID().toString();
        }
    }

    private Long getLong(Map<String, Object> map, String key) {
        Object val = map.get(key);
        if (val instanceof Number n) return n.longValue();
        if (val instanceof String s) {
            try { return Long.parseLong(s); } catch (Exception ignored) {}
        }
        return null;
    }

    private String getString(Map<String, Object> map, String key, String defaultVal) {
        Object val = map.get(key);
        return val != null ? val.toString() : defaultVal;
    }
}
