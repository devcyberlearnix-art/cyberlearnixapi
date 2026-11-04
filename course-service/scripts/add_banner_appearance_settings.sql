-- ==============================================================================
-- MIGRATION: Add Banner Appearance and Readability Settings
-- Target Database: lms_course_db
-- Table: banners
-- ==============================================================================

ALTER TABLE banners ADD COLUMN IF NOT EXISTS overlay_type VARCHAR(20) DEFAULT 'GRADIENT';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS overlay_color VARCHAR(20) DEFAULT '#070709';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS overlay_opacity INTEGER DEFAULT 80;
ALTER TABLE banners ADD COLUMN IF NOT EXISTS gradient_direction VARCHAR(20) DEFAULT 'LEFT_TO_RIGHT';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS heading_color VARCHAR(20) DEFAULT '#FFFEFA';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS description_color VARCHAR(20) DEFAULT '#EAE5DC';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS text_shadow_enabled BOOLEAN DEFAULT true;
ALTER TABLE banners ADD COLUMN IF NOT EXISTS content_alignment VARCHAR(20) DEFAULT 'LEFT';
ALTER TABLE banners ADD COLUMN IF NOT EXISTS vertical_alignment VARCHAR(20) DEFAULT 'CENTER';

UPDATE banners SET 
  overlay_type = COALESCE(overlay_type, 'GRADIENT'),
  overlay_color = COALESCE(overlay_color, '#070709'),
  overlay_opacity = COALESCE(overlay_opacity, 80),
  gradient_direction = COALESCE(gradient_direction, 'LEFT_TO_RIGHT'),
  heading_color = COALESCE(heading_color, '#FFFEFA'),
  description_color = COALESCE(description_color, '#EAE5DC'),
  text_shadow_enabled = COALESCE(text_shadow_enabled, true),
  content_alignment = COALESCE(content_alignment, 'LEFT'),
  vertical_alignment = COALESCE(vertical_alignment, 'CENTER');
