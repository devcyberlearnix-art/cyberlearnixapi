package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiStudyPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiStudyPlanRepository extends JpaRepository<AiStudyPlan, Long> {

    Optional<AiStudyPlan> findByPlanUuid(UUID planUuid);

    Optional<AiStudyPlan> findByPlanUuidAndStudentId(UUID planUuid, UUID studentId);

    List<AiStudyPlan> findByStudentIdOrderByUpdatedAtDesc(UUID studentId);

    List<AiStudyPlan> findByStudentIdAndCourseIdOrderByUpdatedAtDesc(UUID studentId, Long courseId);

    long deleteByPlanUuidAndStudentId(UUID planUuid, UUID studentId);
}

