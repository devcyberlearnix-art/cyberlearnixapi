package com.example.admin.service.storage;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StoredFile {
    private String originalFileName;
    private String storedFileName;
    private String fileUrl;
    private String contentType;
    private long fileSize;
    private Integer width;
    private Integer height;
    private String storageProvider;
}

