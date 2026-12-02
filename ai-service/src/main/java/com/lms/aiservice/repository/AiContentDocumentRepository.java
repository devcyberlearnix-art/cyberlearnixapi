package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiContentDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiContentDocumentRepository extends JpaRepository<AiContentDocument, Long> {

    Optional<AiContentDocument> findByDocumentUuid(UUID documentUuid);

    Optional<AiContentDocument> findByCourseIdAndContentHash(Long courseId, String contentHash);

    List<AiContentDocument> findByCourseId(Long courseId);

    List<AiContentDocument> findByCourseIdAndLectureId(Long courseId, Long lectureId);

    boolean existsByCourseIdAndContentHash(Long courseId, String contentHash);

    long deleteByCourseId(Long courseId);
}

