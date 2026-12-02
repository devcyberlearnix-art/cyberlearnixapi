package com.example.admin.repository.cms;

import com.example.admin.entity.cms.CmsLearningPath;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CmsLearningPathRepository extends JpaRepository<CmsLearningPath, Long> {

    List<CmsLearningPath> findAllByOrderByDisplayOrderAsc();

    List<CmsLearningPath> findByIsPublishedTrueOrderByDisplayOrderAsc();

    Optional<CmsLearningPath> findBySlug(String slug);

    boolean existsBySlug(String slug);
}

