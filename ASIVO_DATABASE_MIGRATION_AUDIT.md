# ASIVO LMS — DATABASE MIGRATION & SCHEMA MANAGEMENT AUDIT
## Flyway / Liquibase Status, Schema Drift Risks, and Version-Controlled Migration Architecture
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead  
**Databases Audited:** 12 PostgreSQL databases on `cyberlearnix-postgres`

---

### 1. Current State of Database Schema Management

A complete audit of all 12 microservice codebases (`build.gradle` and `src/main/resources`) revealed:
1. **Zero Flyway or Liquibase Dependencies:** None of the 12 Spring Boot services currently include Flyway or Liquibase starters in their Gradle configurations.
2. **Dynamic DDL in Non-Production Profiles:** Services rely on Hibernate `spring.jpa.hibernate.ddl-auto=update`. While this allows Hibernate to automatically create missing tables or add columns during development, it poses severe risks for production:
   - Hibernate does not delete columns or rename fields automatically.
   - Index creation, custom constraints, and composite unique keys are frequently skipped or misconfigured.
   - When running in hardened environments with `ddl-auto=validate` or `ddl-auto=none`, any newly added entity property causes Spring Boot application startup to crash.
3. **Database Initialization Pipeline:** Databases are initially created via `docker/init-databases.sql` and seeded with SQL scripts (`seed_permanent_*.sql`).

---

### 2. Schema Drift Case Study: The Curriculum Section Description

The addition of the `description` column to `lms_course_db.sections` serves as an illustrative case study in schema drift:
- When `Section.java` was originally written, the `description` field was absent.
- The SQL seed scripts (`seed_permanent_courses.sql`) inserted sections using `(course_id, title, order_index)` without descriptions.
- When the frontend attempted to pass `description` in `POST /api/v1/courses/{id}/sections`, Jackson rejected the unmapped property with `HTTP 400 Bad Request`.
- Adding `description TEXT` directly via ad-hoc SQL resolved the immediate column requirement in the running container, but if a developer rebuilt the database container from scratch without running Hibernate in update mode, the table would again lack the `description` column!

---

### 3. Remediation Executed: Version-Controlled Migration File

To eliminate schema drift for this domain, a formal migration artifact was established:
- **Location:** `course-service/src/main/resources/db/migration/V1__add_section_description.sql`
- **Contents:**
  ```sql
  -- Asivo LMS Database Migration
  -- Service: course-service
  -- Version: V1__add_section_description.sql
  -- Description: Add optional description column to sections table for rich curriculum metadata

  ALTER TABLE sections ADD COLUMN IF NOT EXISTS description TEXT;

  COMMENT ON COLUMN sections.description IS 'Detailed pedagogical syllabus and module summary for the curriculum section';
  ```

---

### 4. Enterprise Database Migration Standard for Asivo LMS

For full enterprise production readiness, all 12 microservices should transition to Flyway-managed versioned migrations:

1. **Add Flyway Starter to Common Dependencies:**
   ```groovy
   implementation 'org.flywaydb:flyway-core:10.10.0'
   implementation 'org.flywaydb:flyway-database-postgresql:10.10.0'
   ```
2. **Configure Application Properties:**
   ```properties
   spring.jpa.hibernate.ddl-auto=validate
   spring.flyway.enabled=true
   spring.flyway.baseline-on-migrate=true
   spring.flyway.baseline-version=0
   spring.flyway.locations=classpath:db/migration
   ```
3. **Migration Directory Structure:**
   Each service will own its authoritative migrations in `src/main/resources/db/migration/`:
   - `V1__initial_schema.sql`
   - `V2__add_performance_indexes.sql`
   - `V3__curriculum_description.sql`
4. **Zero-Downtime Rule:** All schema alterations must follow the Expand/Contract pattern (e.g. add new nullable column first, deploy code that writes both, backfill data, remove old column in next release).
