CREATE TABLE IF NOT EXISTS cms_learning_paths (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    slug VARCHAR(100) NOT NULL UNIQUE,
    title VARCHAR(255) NOT NULL,
    tagline VARCHAR(255),
    description TEXT NOT NULL,
    skills TEXT NOT NULL DEFAULT '[]',
    duration VARCHAR(100),
    courses_count INTEGER NOT NULL DEFAULT 0,
    salary VARCHAR(255),
    destination VARCHAR(255),
    icon VARCHAR(100),
    display_order INTEGER NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_learning_paths_order ON cms_learning_paths(display_order ASC);
CREATE INDEX IF NOT EXISTS idx_learning_paths_published ON cms_learning_paths(is_published);

CREATE TABLE IF NOT EXISTS cms_faqs (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    category VARCHAR(100) NOT NULL,
    question VARCHAR(500) NOT NULL,
    answer TEXT NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0,
    is_published BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_faqs_category ON cms_faqs(category);
CREATE INDEX IF NOT EXISTS idx_faqs_order ON cms_faqs(display_order ASC);
CREATE INDEX IF NOT EXISTS idx_faqs_published ON cms_faqs(is_published);

-- Seed learning paths if empty
INSERT INTO cms_learning_paths (slug, title, tagline, description, skills, duration, courses_count, salary, destination, display_order, is_published)
SELECT 'backend', 'Staff Backend Systems Architect', 'High-Throughput Distributed Microservices',
       'Master high-concurrency Spring Boot microservices, gRPC protocols, event-driven Kafka pipelines, and distributed transaction sagas.',
       '["Microservices", "Spring Boot 3", "Kafka", "Redis Sentinel", "PostgreSQL 16"]'::jsonb,
       '16 Weeks', 5, '$180,000+ Avg Role Compensation', '/courses?search=backend', 1, true
WHERE NOT EXISTS (SELECT 1 FROM cms_learning_paths WHERE slug = 'backend');

INSERT INTO cms_learning_paths (slug, title, tagline, description, skills, duration, courses_count, salary, destination, display_order, is_published)
SELECT 'cloud', 'Cloud-Native & SRE Infrastructure Lead', 'Resilient Kubernetes & Platform Engineering',
       'Architect containerized environments, manage Kubernetes clusters, automate Terraform provisioning, and practice chaos engineering under live load.',
       '["Kubernetes", "Docker", "AWS", "Terraform", "Prometheus", "CI/CD"]'::jsonb,
       '14 Weeks', 4, '$175,000+ Avg Role Compensation', '/courses?search=cloud', 2, true
WHERE NOT EXISTS (SELECT 1 FROM cms_learning_paths WHERE slug = 'cloud');

INSERT INTO cms_learning_paths (slug, title, tagline, description, skills, duration, courses_count, salary, destination, display_order, is_published)
SELECT 'security', 'Application Security & Zero-Trust Architect', 'Defensive IAM & Cryptographic Protocols',
       'Implement zero-trust security architectures, OAuth2/OIDC federation, API gateways, JWT rotation, and defensive vulnerability scanning.',
       '["Zero-Trust", "OAuth2 / OIDC", "JWT Rotation", "RBAC Matrix", "Pen Testing"]'::jsonb,
       '12 Weeks', 4, '$185,000+ Avg Role Compensation', '/courses?search=security', 3, true
WHERE NOT EXISTS (SELECT 1 FROM cms_learning_paths WHERE slug = 'security');

INSERT INTO cms_learning_paths (slug, title, tagline, description, skills, duration, courses_count, salary, destination, display_order, is_published)
SELECT 'data', 'High-Throughput Data & Storage Engineer', 'Event Streaming & Real-Time Analytics',
       'Design distributed data storage, fine-tune PostgreSQL indexes, implement Redis caching strategies, and process streaming data with Kafka.',
       '["Apache Kafka", "PostgreSQL", "Redis", "Event Streaming", "Query Tuning"]'::jsonb,
       '12 Weeks', 4, '$170,000+ Avg Role Compensation', '/courses?search=data', 4, true
WHERE NOT EXISTS (SELECT 1 FROM cms_learning_paths WHERE slug = 'data');

-- Seed FAQs if empty
INSERT INTO cms_faqs (category, question, answer, display_order, is_published)
SELECT 'SANDBOXES', 'Do I get hands-on access to realistic production sandboxes?',
       'Yes. Courses with practical components provide access to genuine containerized Spring Boot microservices, live PostgreSQL instances, Redis caching, and Kafka message brokers so you practice authentic troubleshooting under production-like conditions.',
       1, true
WHERE NOT EXISTS (SELECT 1 FROM cms_faqs WHERE question LIKE 'Do I get hands-on access%');

INSERT INTO cms_faqs (category, question, answer, display_order, is_published)
SELECT 'CERTIFICATIONS', 'How does cryptographic certificate verification work for employers?',
       'Every completion certificate issued by Asivo LMS includes an unforgeable cryptographic verification identifier and a public verification URL (/certifications). Employers can directly inspect the syllabus criteria, student completion date, and verified grades without requiring any login.',
       2, true
WHERE NOT EXISTS (SELECT 1 FROM cms_faqs WHERE question LIKE 'How does cryptographic certificate%');

INSERT INTO cms_faqs (category, question, answer, display_order, is_published)
SELECT 'CURRICULUM', 'Can I study at my own pace, or are there fixed deadlines?',
       'All enrolled courses grant lifetime access to course materials, source code repositories, and curriculum updates. You can complete lectures, exercises, and assessments according to your own professional schedule.',
       3, true
WHERE NOT EXISTS (SELECT 1 FROM cms_faqs WHERE question LIKE 'Can I study at my own pace%');

INSERT INTO cms_faqs (category, question, answer, display_order, is_published)
SELECT 'CURRICULUM', 'Can I access courses and classroom workspaces on mobile devices?',
       'Yes. Asivo LMS is fully responsive across mobile, tablet, and desktop viewports. You can watch lectures, review documentation, track progress, and browse curriculum tracks comfortably from any modern mobile device.',
       4, true
WHERE NOT EXISTS (SELECT 1 FROM cms_faqs WHERE question LIKE 'Can I access courses and classroom%');

INSERT INTO cms_faqs (category, question, answer, display_order, is_published)
SELECT 'PAYMENTS', 'What happens if a payment fails during checkout?',
       'Our checkout gateway employs server-side idempotent order verification. If a transaction fails or is interrupted, no enrollment charges will be captured, and you can safely retry with alternate payment methods or contact support@asivo.io for immediate assistance.',
       5, true
WHERE NOT EXISTS (SELECT 1 FROM cms_faqs WHERE question LIKE 'What happens if a payment fails%');
