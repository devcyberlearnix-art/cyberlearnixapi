package com.example.admin.service.storage;

import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    StoredFile store(MultipartFile file, String subDirectory);
    boolean delete(String fileUrlOrName);
    boolean exists(String fileUrlOrName);
    String getPublicUrl(String fileName);
}

