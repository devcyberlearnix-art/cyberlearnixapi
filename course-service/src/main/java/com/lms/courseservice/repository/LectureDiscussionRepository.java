package com.lms.courseservice.repository;

import com.lms.courseservice.entity.LectureDiscussion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LectureDiscussionRepository extends JpaRepository<LectureDiscussion, Long> {

    List<LectureDiscussion> findByCourseIdAndIsDeletedFalseOrderByIsPinnedDescCreatedAtDesc(Long courseId);

    List<LectureDiscussion> findByCourseIdAndLectureIdAndIsDeletedFalseOrderByIsPinnedDescCreatedAtDesc(Long courseId, Long lectureId);

    Optional<LectureDiscussion> findByIdAndIsDeletedFalse(Long id);

    long countByCourseIdAndIsDeletedFalse(Long courseId);

    @Query("SELECT d FROM LectureDiscussion d WHERE d.courseId = :courseId AND d.isDeleted = false " +
           "AND (:lectureId IS NULL OR d.lectureId = :lectureId) " +
           "AND (:type IS NULL OR d.type = :type) " +
           "AND (:isResolved IS NULL OR d.isResolved = :isResolved) " +
           "ORDER BY d.isPinned DESC, d.createdAt DESC")
    List<LectureDiscussion> searchDiscussions(
            @Param("courseId") Long courseId,
            @Param("lectureId") Long lectureId,
            @Param("type") String type,
            @Param("isResolved") Boolean isResolved);
}

