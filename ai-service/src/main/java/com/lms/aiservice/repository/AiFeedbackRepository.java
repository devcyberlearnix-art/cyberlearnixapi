package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiFeedbackRepository extends JpaRepository<AiFeedback, Long> {

    Optional<AiFeedback> findByFeedbackUuid(UUID feedbackUuid);

    List<AiFeedback> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    List<AiFeedback> findByMessageUuid(UUID messageUuid);
}

