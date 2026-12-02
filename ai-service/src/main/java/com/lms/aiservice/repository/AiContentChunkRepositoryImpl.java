package com.lms.aiservice.repository;

import com.lms.aiservice.entity.AiContentChunk;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Repository
@RequiredArgsConstructor
public class AiContentChunkRepositoryImpl implements AiContentChunkRepositoryCustom {

    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void saveAllWithVector(List<AiContentChunk> chunks) {
        if (chunks == null || chunks.isEmpty()) return;

        String sql = "INSERT INTO ai_content_chunks " +
                "(chunk_uuid, document_id, course_id, section_id, lecture_id, chunk_index, content, token_count, source_reference, embedding, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, cast(? as vector), ?)";

        jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                AiContentChunk c = chunks.get(i);
                UUID uuid = c.getChunkUuid() != null ? c.getChunkUuid() : UUID.randomUUID();
                ps.setObject(1, uuid);
                ps.setLong(2, c.getDocument().getId());
                ps.setLong(3, c.getCourseId());

                if (c.getSectionId() != null) {
                    ps.setLong(4, c.getSectionId());
                } else {
                    ps.setNull(4, Types.BIGINT);
                }

                if (c.getLectureId() != null) {
                    ps.setLong(5, c.getLectureId());
                } else {
                    ps.setNull(5, Types.BIGINT);
                }

                ps.setInt(6, c.getChunkIndex());
                ps.setString(7, c.getContent());
                ps.setInt(8, c.getTokenCount() != null ? c.getTokenCount() : 0);
                ps.setString(9, c.getSourceReference());
                ps.setString(10, c.getEmbedding());
                ps.setTimestamp(11, Timestamp.valueOf(LocalDateTime.now()));
            }

            @Override
            public int getBatchSize() {
                return chunks.size();
            }
        });

        log.debug("Batch saved {} vector chunks", chunks.size());
    }
}

