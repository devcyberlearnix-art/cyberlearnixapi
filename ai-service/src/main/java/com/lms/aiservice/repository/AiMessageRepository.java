package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiMessageRepository extends JpaRepository<AiMessage, Long> {

    Optional<AiMessage> findByMessageUuid(UUID messageUuid);

    List<AiMessage> findByConversationIdOrderByCreatedAtAsc(Long conversationId);

    List<AiMessage> findByConversationConversationUuidOrderByCreatedAtAsc(UUID conversationUuid);
}

