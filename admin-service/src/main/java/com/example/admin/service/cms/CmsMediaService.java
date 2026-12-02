package com.example.admin.service.cms;

import com.example.admin.dto.ImageValidationResult;
import com.example.admin.entity.cms.CmsMediaAsset;
import com.example.admin.repository.cms.CmsMediaAssetRepository;
import com.example.admin.service.storage.ImageValidationService;
import com.example.admin.service.storage.StorageService;
import com.example.admin.service.storage.StoredFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CmsMediaService {

    private final CmsMediaAssetRepository repository;
    private final StorageService storageService;
    private final ImageValidationService validationService;

    @Transactional
    public CmsMediaAsset uploadMedia(MultipartFile file, String altText, String uploadedBy) {
        ImageValidationResult valResult = validationService.validateGeneralImage(file);
        if (!valResult.isValid()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, valResult.getErrorMessage());
        }

        StoredFile stored = storageService.store(file, "cms");

        CmsMediaAsset asset = CmsMediaAsset.builder()
                .fileName(stored.getOriginalFileName())
                .fileUrl(stored.getFileUrl())
                .mimeType(valResult.getMimeType() != null ? valResult.getMimeType() : file.getContentType())
                .fileSize(stored.getFileSize())
                .altText(altText != null ? altText : stored.getOriginalFileName())
                .uploadedBy(uploadedBy != null ? uploadedBy : "ADMIN")
                .build();

        return repository.save(asset);
    }

    public Page<CmsMediaAsset> getMediaLibrary(int page, int size) {
        return repository.findAllByOrderByCreatedAtDesc(PageRequest.of(page, size));
    }

    @Transactional
    public void deleteMedia(UUID id) {
        repository.findById(id).ifPresent(asset -> {
            storageService.delete(asset.getFileUrl());
            repository.delete(asset);
            log.info("Deleted media asset record and file for {}", asset.getId());
        });
    }
}
