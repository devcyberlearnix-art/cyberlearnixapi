package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiIngestionJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiIngestionJobRepository extends JpaRepository<AiIngestionJob, Long> {

    Optional<AiIngestionJob> findByJobUuid(UUID jobUuid);

    List<AiIngestionJob> findByCourseIdOrderByCreatedAtDesc(Long courseId);

    Optional<AiIngestionJob> findFirstByCourseIdOrderByCreatedAtDesc(Long courseId);
}

