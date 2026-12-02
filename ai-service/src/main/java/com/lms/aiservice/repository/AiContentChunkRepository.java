package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiContentChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiContentChunkRepository extends JpaRepository<AiContentChunk, Long>, AiContentChunkRepositoryCustom {

    Optional<AiContentChunk> findByChunkUuid(UUID chunkUuid);

    List<AiContentChunk> findByCourseId(Long courseId);

    List<AiContentChunk> findByCourseIdAndLectureId(Long courseId, Long lectureId);

    long deleteByCourseId(Long courseId);

    @Query(value = "SELECT cast(c.chunk_uuid as varchar), c.course_id, c.section_id, c.lecture_id, c.content, c.source_reference, (1.0 - (c.embedding <=> cast(?1 as vector))) as similarity " +
            "FROM ai_content_chunks c " +
            "JOIN ai_content_documents d ON c.document_id = d.id " +
            "WHERE c.course_id = ?2 AND d.publication_status = 'PUBLISHED' " +
            "ORDER BY c.embedding <=> cast(?1 as vector) LIMIT ?3", nativeQuery = true)
    List<Object[]> findSimilarChunksByCourse(String vectorString, Long courseId, int limit);

    @Query(value = "SELECT cast(c.chunk_uuid as varchar), c.course_id, c.section_id, c.lecture_id, c.content, c.source_reference, (1.0 - (c.embedding <=> cast(?1 as vector))) as similarity " +
            "FROM ai_content_chunks c " +
            "JOIN ai_content_documents d ON c.document_id = d.id " +
            "WHERE c.course_id = ?2 AND c.lecture_id = ?3 AND d.publication_status = 'PUBLISHED' " +
            "ORDER BY c.embedding <=> cast(?1 as vector) LIMIT ?4", nativeQuery = true)
    List<Object[]> findSimilarChunksByLecture(String vectorString, Long courseId, Long lectureId, int limit);
}
