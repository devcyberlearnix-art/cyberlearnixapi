package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiConversationRepository extends JpaRepository<AiConversation, Long> {

    Optional<AiConversation> findByConversationUuid(UUID conversationUuid);

    Optional<AiConversation> findByConversationUuidAndStudentId(UUID conversationUuid, UUID studentId);

    List<AiConversation> findByStudentIdOrderByUpdatedAtDesc(UUID studentId);

    List<AiConversation> findByStudentIdAndCourseIdOrderByUpdatedAtDesc(UUID studentId, Long courseId);

    boolean existsByConversationUuidAndStudentId(UUID conversationUuid, UUID studentId);

    long deleteByConversationUuidAndStudentId(UUID conversationUuid, UUID studentId);
}

