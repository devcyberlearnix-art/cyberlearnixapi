package com.lms.aiservice.service;

import com.lms.aiservice.dto.RetrievedChunkDto;
import com.lms.aiservice.repository.AiContentChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VectorSearchService {

    private final EmbeddingService embeddingService;
    private final AiContentChunkRepository chunkRepository;

    public static final double DEFAULT_SIMILARITY_THRESHOLD = 0.05;
    public static final int DEFAULT_TOP_K = 5;

    @Transactional(readOnly = true)
    public List<RetrievedChunkDto> search(Long courseId, Long lectureId, String query, int limit, double threshold) {
        if (query == null || query.isBlank() || courseId == null) {
            return List.of();
        }

        String queryVector = embeddingService.generateEmbedding(query);
        int fetchLimit = Math.max(1, Math.min(limit, 20));

        List<Object[]> rawResults;
        if (lectureId != null && lectureId > 0) {
            rawResults = chunkRepository.findSimilarChunksByLecture(queryVector, courseId, lectureId, fetchLimit);
            // If lecture-specific returned few results, expand to course level
            if (rawResults.size() < 2) {
                List<Object[]> courseResults = chunkRepository.findSimilarChunksByCourse(queryVector, courseId, fetchLimit);
                rawResults = mergeResults(rawResults, courseResults, fetchLimit);
            }
        } else {
            rawResults = chunkRepository.findSimilarChunksByCourse(queryVector, courseId, fetchLimit);
        }

        List<RetrievedChunkDto> chunks = new ArrayList<>();
        for (Object[] row : rawResults) {
            if (row.length < 7) continue;

            String chunkUuid = (String) row[0];
            Long cId = row[1] != null ? ((Number) row[1]).longValue() : null;
            Long sId = row[2] != null ? ((Number) row[2]).longValue() : null;
            Long lId = row[3] != null ? ((Number) row[3]).longValue() : null;
            String content = (String) row[4];
            String sourceRef = (String) row[5];
            Double similarity = row[6] != null ? ((Number) row[6]).doubleValue() : 0.0;

            if (similarity >= threshold) {
                chunks.add(RetrievedChunkDto.builder()
                        .chunkUuid(chunkUuid)
                        .courseId(cId)
                        .sectionId(sId)
                        .lectureId(lId)
                        .content(content)
                        .sourceReference(sourceRef)
                        .similarity(similarity)
                        .build());
            }
        }

        log.debug("Vector search for course {} with query '{}' returned {} relevant chunks above threshold {}",
                courseId, query, chunks.size(), threshold);

        return chunks;
    }

    private List<Object[]> mergeResults(List<Object[]> primary, List<Object[]> secondary, int limit) {
        List<Object[]> merged = new ArrayList<>(primary);
        for (Object[] sec : secondary) {
            if (merged.size() >= limit) break;
            String secUuid = (String) sec[0];
            boolean exists = merged.stream().anyMatch(m -> secUuid.equals(m[0]));
            if (!exists) {
                merged.add(sec);
            }
        }
        return merged;
    }
}
