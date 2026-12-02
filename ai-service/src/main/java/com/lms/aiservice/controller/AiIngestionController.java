package com.lms.aiservice.controller;

import com.lms.aiservice.dto.IngestCourseResponse;
import com.lms.aiservice.entity.AiIngestionJob;
import com.lms.aiservice.repository.AiIngestionJobRepository;
import com.lms.aiservice.security.JwtTokenFilter;
import com.lms.aiservice.service.CourseContentIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ai/ingest")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Knowledge Ingestion", description = "Course content ingestion and vectorization")
public class AiIngestionController {

    private final CourseContentIngestionService ingestionService;
    private final AiIngestionJobRepository ingestionJobRepository;

    private String extractRawToken(HttpServletRequest request) {
        Object tokenAttr = request.getAttribute(JwtTokenFilter.RAW_TOKEN_ATTRIBUTE);
        if (tokenAttr != null) return tokenAttr.toString();
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) return header.substring(7);
        return null;
    }

    @PostMapping("/courses/{courseId}")
    @PreAuthorize("hasAnyRole('MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Ingest Course Content", description = "Parses course curriculum, extracts text, chunks, embeds, and stores in vector store.")
    public ResponseEntity<IngestCourseResponse> ingestCourse(
            @PathVariable Long courseId,
            HttpServletRequest request) {
        String rawToken = extractRawToken(request);
        IngestCourseResponse response = ingestionService.ingestCourseContent(courseId, rawToken);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/courses/{courseId}/status")
    @PreAuthorize("hasAnyRole('MAIN_ADMIN', 'SUB_ADMIN', 'ADMIN', 'INSTRUCTOR', 'STUDENT')")
    @Operation(summary = "Get Ingestion Status", description = "Returns the status and chunk counts of recent ingestion jobs.")
    public ResponseEntity<Map<String, Object>> getIngestionStatus(@PathVariable Long courseId) {
        Optional<AiIngestionJob> job = ingestionJobRepository.findFirstByCourseIdOrderByCreatedAtDesc(courseId);
        if (job.isEmpty()) {
            return ResponseEntity.ok(Map.of(
                    "courseId", courseId,
                    "status", "NOT_INGESTED",
                    "chunksIngested", 0
            ));
        }
        AiIngestionJob j = job.get();
        return ResponseEntity.ok(Map.of(
                "courseId", courseId,
                "jobUuid", j.getJobUuid(),
                "status", j.getStatus(),
                "chunksIngested", j.getChunksIngested(),
                "createdAt", j.getCreatedAt(),
                "errorMessage", j.getErrorMessage() != null ? j.getErrorMessage() : ""
        ));
    }
}

