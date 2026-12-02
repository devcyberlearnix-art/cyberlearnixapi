package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiLearningMemory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiLearningMemoryRepository extends JpaRepository<AiLearningMemory, Long> {

    Optional<AiLearningMemory> findByMemoryUuid(UUID memoryUuid);

    List<AiLearningMemory> findByStudentIdOrderByUpdatedAtDesc(UUID studentId);

    List<AiLearningMemory> findByStudentIdAndCourseIdOrderByUpdatedAtDesc(UUID studentId, Long courseId);

    List<AiLearningMemory> findByStudentIdAndMemoryType(UUID studentId, String memoryType);

    long deleteByStudentId(UUID studentId);

    long deleteByMemoryUuidAndStudentId(UUID memoryUuid, UUID studentId);
}

