package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiAuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AiAuditEventRepository extends JpaRepository<AiAuditEvent, Long> {

    List<AiAuditEvent> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<AiAuditEvent> findByAction(String action);
}

