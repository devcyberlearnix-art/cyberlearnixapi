-- Classroom Discussions Migration
CREATE TABLE IF NOT EXISTS lecture_discussions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_id BIGINT NOT NULL,
    section_id BIGINT,
    lecture_id BIGINT,
    user_id VARCHAR(100) NOT NULL,
    user_name VARCHAR(150) NOT NULL,
    user_avatar VARCHAR(500),
    user_role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    title VARCHAR(255),
    content TEXT NOT NULL,
    type VARCHAR(50) NOT NULL DEFAULT 'qa',
    is_pinned BOOLEAN NOT NULL DEFAULT false,
    is_resolved BOOLEAN NOT NULL DEFAULT false,
    is_edited BOOLEAN NOT NULL DEFAULT false,
    is_deleted BOOLEAN NOT NULL DEFAULT false,
    upvotes INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT lecture_discussions_course_id_fkey FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT lecture_discussions_lecture_id_fkey FOREIGN KEY (lecture_id) REFERENCES lectures(id) ON DELETE SET NULL,
    CONSTRAINT lecture_discussions_section_id_fkey FOREIGN KEY (section_id) REFERENCES sections(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_discussions_course_lecture ON lecture_discussions(course_id, lecture_id, is_deleted);
CREATE INDEX IF NOT EXISTS idx_discussions_created_at ON lecture_discussions(created_at DESC);

CREATE TABLE IF NOT EXISTS discussion_replies (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    discussion_id BIGINT NOT NULL,
    user_id VARCHAR(100) NOT NULL,
    user_name VARCHAR(150) NOT NULL,
    user_avatar VARCHAR(500),
    user_role VARCHAR(50) NOT NULL DEFAULT 'STUDENT',
    content TEXT NOT NULL,
    is_instructor_answer BOOLEAN NOT NULL DEFAULT false,
    is_edited BOOLEAN NOT NULL DEFAULT false,
    is_deleted BOOLEAN NOT NULL DEFAULT false,
    upvotes INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT discussion_replies_discussion_id_fkey FOREIGN KEY (discussion_id) REFERENCES lecture_discussions(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_replies_discussion ON discussion_replies(discussion_id, is_deleted);

CREATE TABLE IF NOT EXISTS discussion_upvotes (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    target_type VARCHAR(20) NOT NULL,
    target_id BIGINT NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uk_discussion_upvote UNIQUE (user_id, target_type, target_id)
);

