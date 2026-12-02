-- Asivo LMS Database Migration
-- Service: course-service
-- Version: V1__add_section_description.sql
-- Description: Add optional description column to sections table for rich curriculum metadata

ALTER TABLE sections ADD COLUMN IF NOT EXISTS description TEXT;

COMMENT ON COLUMN sections.description IS 'Detailed pedagogical syllabus and module summary for the curriculum section';

