package com.lms.aiservice.service;

import com.lms.aiservice.entity.AiContentChunk;
import com.lms.aiservice.entity.AiContentDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChunkingService {

    private final EmbeddingService embeddingService;

    private static final int MAX_CHUNK_CHARS = 1800;
    private static final int OVERLAP_CHARS = 200;

    /**
     * Splits document text into overlapping chunks, enriches with metadata, and generates embeddings.
     */
    public List<AiContentChunk> createChunks(AiContentDocument document, String text, String sourceReference) {
        List<AiContentChunk> chunks = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return chunks;
        }

        List<String> rawChunks = splitText(text);
        for (int i = 0; i < rawChunks.size(); i++) {
            String chunkText = rawChunks.get(i).trim();
            if (chunkText.isBlank()) continue;

            String embedding = embeddingService.generateEmbedding(chunkText);
            int estimatedTokens = Math.max(1, chunkText.length() / 4);

            AiContentChunk chunk = AiContentChunk.builder()
                    .document(document)
                    .courseId(document.getCourseId())
                    .sectionId(document.getSectionId())
                    .lectureId(document.getLectureId())
                    .chunkIndex(i)
                    .content(chunkText)
                    .tokenCount(estimatedTokens)
                    .sourceReference(sourceReference)
                    .embedding(embedding)
                    .build();

            chunks.add(chunk);
        }

        return chunks;
    }

    private List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();
        if (text.length() <= MAX_CHUNK_CHARS) {
            chunks.add(text);
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + MAX_CHUNK_CHARS, text.length());

            // Try to break on paragraph or sentence boundary
            if (end < text.length()) {
                int paragraphBreak = text.lastIndexOf("\n\n", end);
                if (paragraphBreak > start + (MAX_CHUNK_CHARS / 2)) {
                    end = paragraphBreak + 2;
                } else {
                    int sentenceBreak = text.lastIndexOf(". ", end);
                    if (sentenceBreak > start + (MAX_CHUNK_CHARS / 2)) {
                        end = sentenceBreak + 2;
                    }
                }
            }

            String chunk = text.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= text.length()) {
                break;
            }

            // Move start forward with overlap
            start = Math.max(start + 1, end - OVERLAP_CHARS);
        }

        return chunks;
    }
}

