package com.lms.courseservice.repository;

import com.lms.courseservice.entity.DiscussionUpvote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DiscussionUpvoteRepository extends JpaRepository<DiscussionUpvote, Long> {

    boolean existsByUserIdAndTargetTypeAndTargetId(String userId, String targetType, Long targetId);

    Optional<DiscussionUpvote> findByUserIdAndTargetTypeAndTargetId(String userId, String targetType, Long targetId);

    void deleteByUserIdAndTargetTypeAndTargetId(String userId, String targetType, Long targetId);

    long countByTargetTypeAndTargetId(String targetType, Long targetId);
}

