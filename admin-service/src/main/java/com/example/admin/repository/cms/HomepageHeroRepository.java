package com.example.admin.repository.cms;

import com.example.admin.entity.cms.HomepageHero;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface HomepageHeroRepository extends JpaRepository<HomepageHero, UUID> {

    @Query("SELECT h FROM HomepageHero h WHERE h.status = 'PUBLISHED' AND h.isDeleted = false " +
           "AND (h.startDate IS NULL OR h.startDate <= :now) " +
           "AND (h.endDate IS NULL OR h.endDate >= :now) " +
           "ORDER BY h.displayPriority DESC, h.publishedAt DESC")
    List<HomepageHero> findActivePublishedHeroes(@Param("now") LocalDateTime now);

    List<HomepageHero> findByIsDeletedFalseOrderByDisplayPriorityDescUpdatedAtDesc();

    List<HomepageHero> findByStatusAndIsDeletedFalseOrderByDisplayPriorityDescUpdatedAtDesc(String status);

    List<HomepageHero> findByIsDeletedTrueOrderByDeletedAtDesc();

    Optional<HomepageHero> findByIdAndIsDeletedFalse(UUID id);

    List<HomepageHero> findByStatusAndIsDeletedFalse(String status);
}

