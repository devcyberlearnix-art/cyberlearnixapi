-- ==============================================================================
-- ASIVO AI SERVICE — ISOLATED DATABASE SCHEMA (lms_ai_db)
-- Strict Microservice Boundary: All foreign identifiers are stored as references.
-- NO cross-database foreign keys, joins, or dependencies.
-- ==============================================================================

CREATE TABLE IF NOT EXISTS ai_conversations (
    id BIGSERIAL PRIMARY KEY,
    conversation_uuid UUID NOT NULL UNIQUE,
    student_id UUID NOT NULL,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_conv_student ON ai_conversations(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_conv_course ON ai_conversations(course_id);
CREATE INDEX IF NOT EXISTS idx_ai_conv_uuid ON ai_conversations(conversation_uuid);

CREATE TABLE IF NOT EXISTS ai_messages (
    id BIGSERIAL PRIMARY KEY,
    message_uuid UUID NOT NULL UNIQUE,
    conversation_id BIGINT NOT NULL REFERENCES ai_conversations(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    page_type VARCHAR(50),
    lecture_id BIGINT,
    quiz_id BIGINT,
    assignment_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_msg_conv ON ai_messages(conversation_id);
CREATE INDEX IF NOT EXISTS idx_ai_msg_created ON ai_messages(created_at);

CREATE TABLE IF NOT EXISTS ai_audit_events (
    id BIGSERIAL PRIMARY KEY,
    event_uuid UUID NOT NULL UNIQUE,
    student_id UUID,
    action VARCHAR(100) NOT NULL,
    resource_type VARCHAR(50),
    resource_id VARCHAR(100),
    status VARCHAR(30) NOT NULL,
    details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_audit_student ON ai_audit_events(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_audit_action ON ai_audit_events(action);

CREATE TABLE IF NOT EXISTS ai_usage_records (
    id BIGSERIAL PRIMARY KEY,
    record_uuid UUID NOT NULL UNIQUE,
    student_id UUID NOT NULL,
    course_id BIGINT,
    request_count INT NOT NULL DEFAULT 1,
    estimated_tokens INT NOT NULL DEFAULT 0,
    usage_date DATE NOT NULL DEFAULT CURRENT_DATE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_usage_student_date ON ai_usage_records(student_id, usage_date);

-- Phase 2 RAG Knowledge & Vector Ingestion
CREATE TABLE IF NOT EXISTS ai_content_documents (
    id BIGSERIAL PRIMARY KEY,
    document_uuid UUID NOT NULL UNIQUE,
    course_id BIGINT NOT NULL,
    section_id BIGINT,
    lecture_id BIGINT,
    title VARCHAR(255) NOT NULL,
    content_type VARCHAR(50) NOT NULL,
    source_uri TEXT,
    content_hash VARCHAR(64) NOT NULL,
    publication_status VARCHAR(50) NOT NULL DEFAULT 'PUBLISHED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_doc_course ON ai_content_documents(course_id);
CREATE INDEX IF NOT EXISTS idx_ai_doc_lecture ON ai_content_documents(lecture_id);
CREATE INDEX IF NOT EXISTS idx_ai_doc_hash ON ai_content_documents(content_hash);

CREATE TABLE IF NOT EXISTS ai_content_chunks (
    id BIGSERIAL PRIMARY KEY,
    chunk_uuid UUID NOT NULL UNIQUE,
    document_id BIGINT NOT NULL REFERENCES ai_content_documents(id) ON DELETE CASCADE,
    course_id BIGINT NOT NULL,
    section_id BIGINT,
    lecture_id BIGINT,
    chunk_index INT NOT NULL,
    content TEXT NOT NULL,
    token_count INT NOT NULL DEFAULT 0,
    source_reference VARCHAR(500) NOT NULL,
    embedding vector(1536),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_chunks_course ON ai_content_chunks(course_id);
CREATE INDEX IF NOT EXISTS idx_ai_chunks_lecture ON ai_content_chunks(lecture_id);
CREATE INDEX IF NOT EXISTS idx_ai_chunks_doc ON ai_content_chunks(document_id);
CREATE INDEX IF NOT EXISTS idx_ai_chunks_embedding ON ai_content_chunks USING hnsw (embedding vector_cosine_ops);

CREATE TABLE IF NOT EXISTS ai_ingestion_jobs (
    id BIGSERIAL PRIMARY KEY,
    job_uuid UUID NOT NULL UNIQUE,
    course_id BIGINT NOT NULL,
    status VARCHAR(50) NOT NULL,
    chunks_ingested INT NOT NULL DEFAULT 0,
    error_message TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_jobs_course ON ai_ingestion_jobs(course_id);

-- Phase 3 Student Memory & Learning Intelligence
CREATE TABLE IF NOT EXISTS ai_learning_memory (
    id BIGSERIAL PRIMARY KEY,
    memory_uuid UUID NOT NULL UNIQUE,
    student_id UUID NOT NULL,
    course_id BIGINT,
    memory_type VARCHAR(50) NOT NULL,
    topic VARCHAR(255) NOT NULL,
    detail TEXT NOT NULL,
    confidence_score DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_mem_student ON ai_learning_memory(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_mem_type ON ai_learning_memory(memory_type);

-- Phase 4 Study Planning & Student Feedback
CREATE TABLE IF NOT EXISTS ai_study_plans (
    id BIGSERIAL PRIMARY KEY,
    plan_uuid UUID NOT NULL UNIQUE,
    student_id UUID NOT NULL,
    course_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    goal_description TEXT NOT NULL,
    target_days INT NOT NULL,
    daily_minutes INT NOT NULL,
    plan_data TEXT NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_plans_student ON ai_study_plans(student_id);
CREATE INDEX IF NOT EXISTS idx_ai_plans_course ON ai_study_plans(course_id);

CREATE TABLE IF NOT EXISTS ai_feedback (
    id BIGSERIAL PRIMARY KEY,
    feedback_uuid UUID NOT NULL UNIQUE,
    student_id UUID NOT NULL,
    message_uuid UUID NOT NULL,
    rating INT NOT NULL,
    comment TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_ai_fb_student ON ai_feedback(student_id);


