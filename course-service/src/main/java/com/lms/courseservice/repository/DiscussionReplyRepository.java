package com.lms.courseservice.repository;

import com.lms.courseservice.entity.DiscussionReply;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscussionReplyRepository extends JpaRepository<DiscussionReply, Long> {

    List<DiscussionReply> findByDiscussionIdAndIsDeletedFalseOrderByCreatedAtAsc(Long discussionId);

    Optional<DiscussionReply> findByIdAndIsDeletedFalse(Long id);

    long countByDiscussionIdAndIsDeletedFalse(Long discussionId);
}

