package com.example.admin.repository.cms;

import com.example.admin.entity.cms.HomepageHeroAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface HomepageHeroAuditLogRepository extends JpaRepository<HomepageHeroAuditLog, UUID> {

    List<HomepageHeroAuditLog> findByHeroIdOrderByPerformedAtDesc(UUID heroId);
}

