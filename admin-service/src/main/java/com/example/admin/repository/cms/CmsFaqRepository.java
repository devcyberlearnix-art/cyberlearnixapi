package com.example.admin.repository.cms;

import com.example.admin.entity.cms.CmsFaq;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CmsFaqRepository extends JpaRepository<CmsFaq, Long> {

    List<CmsFaq> findAllByOrderByDisplayOrderAsc();

    List<CmsFaq> findByIsPublishedTrueOrderByDisplayOrderAsc();

    List<CmsFaq> findByCategoryIgnoreCaseAndIsPublishedTrueOrderByDisplayOrderAsc(String category);

    List<CmsFaq> findByCategoryIgnoreCaseOrderByDisplayOrderAsc(String category);
}

