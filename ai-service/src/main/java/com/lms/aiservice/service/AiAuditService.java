package com.lms.aiservice.service;

import com.lms.aiservice.entity.AiAuditEvent;
import com.lms.aiservice.entity.AiUsageRecord;
import com.lms.aiservice.repository.AiAuditEventRepository;
import com.lms.aiservice.repository.AiUsageRecordRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class AiAuditService {

    private final AiAuditEventRepository auditEventRepository;
    private final AiUsageRecordRepository usageRecordRepository;

    @Transactional
    public void logEvent(UUID studentId, String action, String resourceType, String resourceId,
                         String status, String details, String ipAddress) {
        try {
            AiAuditEvent event = AiAuditEvent.builder()
                    .studentId(studentId)
                    .action(action)
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .status(status)
                    .details(details)
                    .ipAddress(ipAddress)
                    .build();
            auditEventRepository.save(event);
        } catch (Exception e) {
            log.error("Failed to persist AI audit event: {}", e.getMessage(), e);
        }
    }

    @Transactional
    public void recordUsage(UUID studentId, Long courseId, int estimatedTokens) {
        try {
            LocalDate today = LocalDate.now();
            Optional<AiUsageRecord> existing = usageRecordRepository
                    .findByStudentIdAndCourseIdAndUsageDate(studentId, courseId, today);

            if (existing.isPresent()) {
                AiUsageRecord record = existing.get();
                record.setRequestCount(record.getRequestCount() + 1);
                record.setEstimatedTokens(record.getEstimatedTokens() + estimatedTokens);
                usageRecordRepository.save(record);
            } else {
                AiUsageRecord record = AiUsageRecord.builder()
                        .studentId(studentId)
                        .courseId(courseId)
                        .requestCount(1)
                        .estimatedTokens(estimatedTokens)
                        .usageDate(today)
                        .build();
                usageRecordRepository.save(record);
            }
        } catch (Exception e) {
            log.error("Failed to record AI usage: {}", e.getMessage(), e);
        }
    }
}

