package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiUsageRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiUsageRecordRepository extends JpaRepository<AiUsageRecord, Long> {

    Optional<AiUsageRecord> findByStudentIdAndUsageDate(UUID studentId, LocalDate usageDate);

    Optional<AiUsageRecord> findByStudentIdAndCourseIdAndUsageDate(UUID studentId, Long courseId, LocalDate usageDate);
}

