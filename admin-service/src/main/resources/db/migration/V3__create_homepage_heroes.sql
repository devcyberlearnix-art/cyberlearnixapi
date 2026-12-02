CREATE TABLE IF NOT EXISTS homepage_heroes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    campaign_name VARCHAR(150) NOT NULL,
    badge_text VARCHAR(100),
    secondary_badge_text VARCHAR(100),
    heading VARCHAR(250) NOT NULL,
    heading_emphasis VARCHAR(150),
    description TEXT,
    primary_cta_text VARCHAR(100),
    primary_cta_url VARCHAR(500),
    primary_cta_visible BOOLEAN NOT NULL DEFAULT true,
    secondary_cta_text VARCHAR(100),
    secondary_cta_url VARCHAR(500),
    secondary_cta_visible BOOLEAN NOT NULL DEFAULT true,
    desktop_image_url VARCHAR(500),
    mobile_image_url VARCHAR(500),
    search_placeholder VARCHAR(200),
    search_visible BOOLEAN NOT NULL DEFAULT true,
    text_alignment VARCHAR(20) NOT NULL DEFAULT 'center',
    styling_json TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    start_date TIMESTAMP WITHOUT TIME ZONE,
    end_date TIMESTAMP WITHOUT TIME ZONE,
    display_priority INTEGER NOT NULL DEFAULT 0,
    is_deleted BOOLEAN NOT NULL DEFAULT false,
    deleted_at TIMESTAMP WITHOUT TIME ZONE,
    deleted_by VARCHAR(100),
    version INTEGER NOT NULL DEFAULT 1,
    created_by VARCHAR(100),
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_by VARCHAR(100),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    published_by VARCHAR(100),
    published_at TIMESTAMP WITHOUT TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_heroes_status ON homepage_heroes(status);
CREATE INDEX IF NOT EXISTS idx_heroes_priority ON homepage_heroes(display_priority DESC);
CREATE INDEX IF NOT EXISTS idx_heroes_deleted ON homepage_heroes(is_deleted);
CREATE INDEX IF NOT EXISTS idx_heroes_created ON homepage_heroes(created_at DESC);

CREATE TABLE IF NOT EXISTS homepage_hero_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    hero_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    performed_by VARCHAR(100) NOT NULL,
    performed_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    snapshot_json TEXT,
    notes VARCHAR(500)
);

CREATE INDEX IF NOT EXISTS idx_hero_audit_hero_id ON homepage_hero_audit_logs(hero_id);
CREATE INDEX IF NOT EXISTS idx_hero_audit_performed_at ON homepage_hero_audit_logs(performed_at DESC);

-- Seed initial clean active published hero campaign
INSERT INTO homepage_heroes (
    campaign_name,
    badge_text,
    secondary_badge_text,
    heading,
    heading_emphasis,
    description,
    primary_cta_text,
    primary_cta_url,
    primary_cta_visible,
    secondary_cta_text,
    secondary_cta_url,
    secondary_cta_visible,
    desktop_image_url,
    mobile_image_url,
    search_placeholder,
    search_visible,
    text_alignment,
    status,
    display_priority,
    is_deleted,
    created_by,
    published_by,
    published_at
)
SELECT 
    'Core Architecture Curriculum 2026',
    'Architecture Curriculum',
    'Verified Production Track',
    'Cloud-Native Resilience & Event Sagas',
    'On Real Architecture.',
    'Zero synthetic boilerplate. Learn distributed microservices, fullstack design systems, security verification, and cloud-native resilience directly from verified engineering leads.',
    'Explore Certified Tracks',
    '/courses',
    true,
    'Platform Topology',
    '/admin/command-center',
    true,
    '/api/v1/public/media/8aa26636-5c3c-462b-82ba-18b9544fe9c9_image_2c2e166e.jpg',
    null,
    'Search verified topics, microservices, or architectures...',
    true,
    'center',
    'PUBLISHED',
    10,
    false,
    'SYSTEM',
    'SYSTEM',
    now()
WHERE NOT EXISTS (SELECT 1 FROM homepage_heroes WHERE is_deleted = false);

