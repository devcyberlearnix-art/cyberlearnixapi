package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiContentChunk;

import java.util.List;

public interface AiContentChunkRepositoryCustom {
    void saveAllWithVector(List<AiContentChunk> chunks);
}

