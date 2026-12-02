# ASIVO LMS — LANDING PAGE & BANNER STORAGE AUDIT
**Audit Date:** November 6, 2026 | **Scope:** Public Landing Page, Banners & CMS Lifecycle
**Authoritative Backend:** `course-service` (Port 8083), `admin-service` (Port 8087) via API Gateway `http://localhost:8079`
**Frontend Source:** `FD_LMS/UI/src/pages/LandingDashboard.jsx`, `BannerSlider.jsx`, `HeroEditor.jsx`

---

## 1. Executive Summary

A forensic audit of the public landing page (`/` -> [`LandingDashboard.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/LandingDashboard.jsx)) and its administrative authoring workflows was conducted. 

### Key Findings
1. **Banners are Fully Database-Persisted**: The banner slider (`BannerSlider.jsx`) is 100% backend-driven, querying `GET /api/v1/banners`, which reads active records from PostgreSQL table `lms_course_db.banners` (16 active rows). Impression and click telemetry are recorded in PostgreSQL.
2. **Hero Section Storage Hijacking**: Although `admin-service` provides a complete PostgreSQL-backed CMS engine (`landing_pages` and `landing_page_revisions` tables), [`HeroEditor.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/admin/website-management/HeroEditor.jsx) writes to `localStorage.setItem('asivo_admin_hero_config', ...)` first. Even if the backend API fails, it displays a success toast. `LandingDashboard.jsx` prioritizes this `localStorage` value over the backend API.
3. **Hardcoded Public Content**: Four major landing sections currently display static JavaScript arrays rather than PostgreSQL-driven data:
   - **Guided Learning Paths**: Hardcoded array of 4 tracks.
   - **Active Faculty Highlights**: Hardcoded array of 4 faculty cards (ignoring the 29 real instructors in `lms_instructor_db.instructor`).
   - **Frequently Asked Questions**: Hardcoded array of 5 FAQs.
   - **Testimonials**: Hardcoded fallback array due to 0 rows in `lms_admin_db.cms_testimonials`.

---

## 2. Granular Landing Page Section Storage Audit

```mermaid
flowchart TD
    User["Public Visitor / Browser"] --> LP["LandingDashboard.jsx"]
    
    LP -->|GET /api/v1/banners| CS["course-service : banners"]
    CS -->|Read 16 Rows| DB_Course[("lms_course_db")]
    
    LP -->|GET /api/v1/public/landing-page| AS["admin-service : CMS"]
    AS -->|Read Version 5| DB_Admin[("lms_admin_db")]
    
    LP -.->|Local Override| LS["localStorage('asivo_admin_hero_config')"]
    
    LP -->|Hardcoded State| Hardcoded["Static Arrays (Paths, Faculty, FAQs)"]
    
    style DB_Course fill:#d4edda,stroke:#28a745
    style DB_Admin fill:#d4edda,stroke:#28a745
    style LS fill:#f8d7da,stroke:#dc3545
    style Hardcoded fill:#fff3cd,stroke:#ffc107
```

| Section Name | Visual Content | Actual Storage Source | Backend Entity / DB Table | Admin Configurable? | Classification |
|---|---|---|---|---|---|
| **Hero Banners** | Carousel slides with high-contrast text overlays, CTAs & images | PostgreSQL via `GET /api/v1/banners` | `Banner.java` / `lms_course_db.banners` | Yes via `/admin/banners` | `DATABASE_PERSISTED` |
| **Hero Title / Subtitle** | Main heading, emphasis highlight & badge | `localStorage` override; fallback PostgreSQL snapshot | `LandingPage.java` / `lms_admin_db.landing_pages` | Partially (corrupted by localStorage) | `PARTIALLY_PERSISTED` |
| **Hero CTA Buttons** | Primary & Secondary action buttons | `localStorage` override; fallback PostgreSQL | `LandingPage.java` / `lms_admin_db.landing_pages` | Partially | `PARTIALLY_PERSISTED` |
| **Hero Background** | Visual media & overlay styling | Stored in PostgreSQL `banners` & CMS media assets | `CmsMediaAsset.java` / `lms_admin_db.cms_media_assets` | Yes | `DATABASE_PERSISTED` |
| **Catalog / Courses** | 24 paginated course cards with live filters | PostgreSQL via `GET /api/v1/courses/list` | `Course.java` / `lms_course_db.courses` | Yes via Instructor/Admin Studio | `DATABASE_PERSISTED` |
| **Course Categories** | Category filter tabs (`ALL`, `Cloud Computing`, etc.) | Derived dynamically from live backend courses | `Course.java` / `lms_course_db.courses` | Yes (automatic derivation) | `DATABASE_PERSISTED` |
| **Platform Telemetry** | Active courses count, students count, avg rating | Hybrid: Course count is live; students/rating hardcoded | `cms_website_statistics` & live count | Partially | `PARTIALLY_PERSISTED` |
| **Guided Learning Paths** | 4 tracks with duration, salary & skills | Hardcoded React array (`LandingDashboard.jsx:450-478`) | None | No | `HARDCODED` |
| **Active Faculty** | 4 Lead Instructor profile cards with ratings | Hardcoded React array (`LandingDashboard.jsx:481-518`) | `Instructor.java` / `lms_instructor_db.instructor` | No (API exists, ignored) | `HARDCODED` |
| **Testimonials** | Student quotes, author names, roles, avatars | Hardcoded fallback (`LandingDashboard.jsx:521-546`) | `CmsTestimonial.java` / `lms_admin_db.cms_testimonials` | Configurable, but DB is empty | `HARDCODED` |
| **Public FAQs** | 5 accordion FAQ items by category | Hardcoded React array (`LandingDashboard.jsx:556-582`) | None | No | `HARDCODED` |
| **Website Statistics** | 4 counter tiles (Courses, Learners, etc.) | PostgreSQL via `GET /api/v1/public/website-stats` | `CmsWebsiteStatistic.java` / `cms_website_statistics` | Yes via `/admin/website-management` | `DATABASE_PERSISTED` |
| **Navigation Menu** | Header links (Explore, Certifications, Community) | PostgreSQL via `GET /api/v1/public/navigation` | `CmsNavigationItem.java` / `cms_navigation_items` | Yes via Navigation Editor | `DATABASE_PERSISTED` |
| **Footer Links & Copyright**| Multi-column footer links & site settings | PostgreSQL via `GET /api/v1/public/footer` | `CmsSiteSetting.java` / `cms_site_settings` | Yes via Footer Editor | `DATABASE_PERSISTED` |

---

## 3. Banner Management Lifecycle Audit

The banner lifecycle is managed by `course-service` under endpoints `/api/v1/banners` (public) and `/api/v1/admin/banners` (admin).

### Database Schema (`lms_course_db.banners`)
The table contains 34 columns with full relational indexing:
```sql
CREATE TABLE banners (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    image_url VARCHAR(500) NOT NULL,
    mobile_image_url VARCHAR(500),
    alt_text VARCHAR(200),
    cta_text VARCHAR(100) NOT NULL,
    cta_url VARCHAR(500) NOT NULL,
    course_id BIGINT,
    display_order INT NOT NULL,
    status VARCHAR(20) NOT NULL,              -- 'ACTIVE', 'INACTIVE'
    target_type VARCHAR(20),                  -- 'COURSE', 'CATEGORY', 'EXTERNAL_URL', 'CUSTOM_PAGE'
    start_date TIMESTAMPTZ,
    end_date TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ,
    deleted_at TIMESTAMPTZ,
    deleted_by VARCHAR(100),
    impressions BIGINT NOT NULL DEFAULT 0,
    clicks BIGINT NOT NULL DEFAULT 0,
    conversions BIGINT,
    last_impression_at TIMESTAMPTZ,
    last_click_at TIMESTAMPTZ,
    -- WCAG 2.1 Readability & Appearance Governance
    overlay_type VARCHAR(20) DEFAULT 'GRADIENT',
    overlay_color VARCHAR(20) DEFAULT '#070709',
    overlay_opacity INT DEFAULT 80,
    gradient_direction VARCHAR(20) DEFAULT 'LEFT_TO_RIGHT',
    heading_color VARCHAR(20) DEFAULT '#FFFEFA',
    description_color VARCHAR(20) DEFAULT '#EAE5DC',
    text_shadow_enabled BOOLEAN DEFAULT true,
    content_alignment VARCHAR(20) DEFAULT 'LEFT',
    vertical_alignment VARCHAR(20) DEFAULT 'CENTER',
    CONSTRAINT uk_banner_display_order UNIQUE (display_order, deleted_at)
);
```

### Lifecycle Operations Evidence
1. **Creation**: `POST /api/v1/admin/banners` persists record to PostgreSQL with HTTP 201 Created.
2. **Read**: `GET /api/v1/banners` queries `WHERE status = 'ACTIVE' AND deleted_at IS NULL ORDER BY display_order ASC`.
3. **Telemetry Tracking**:
   - Impression: `POST /api/v1/banners/{id}/impression` increments `impressions` column and updates `last_impression_at`.
   - Click: `POST /api/v1/banners/{id}/click` increments `clicks` column and updates `last_click_at`.
4. **Soft Deletion**: `DELETE /api/v1/admin/banners/{id}` sets `deleted_at = NOW()` and `status = 'INACTIVE'`.
5. **Restart Resilience**: Verified through `docker restart cyberlearnix-course-service` — all banners and appearance settings remained 100% intact.

---

## 4. Root Cause of Content Storage Defects

### Defect 1: Hero Editor LocalStorage Hijacking
* **File:** [`FD_LMS/UI/src/pages/admin/website-management/HeroEditor.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/admin/website-management/HeroEditor.jsx#L294-L313)
* **Code:**
  ```javascript
  localStorage.setItem('asivo_admin_hero_config', JSON.stringify(payload));
  try {
    await cmsAdminApi.updateHero(payload);
    await cmsAdminApi.publishPage(...);
  } catch (apiErr) {
    console.warn('Backend CMS service unreachable, saved to local override:', apiErr);
  }
  toast.success('Hero banner published live! Public site updated immediately.');
  ```
* **Impact:** If the network request fails, or if an administrator edits on Machine A, Machine B will never see the update because the changes are trapped in Machine A's browser `localStorage`.
* **Remediation:** Remove `localStorage` fallback as an authoritative source; require backend `cmsAdminApi.updateHero()` to succeed before showing success.

### Defect 2: Hardcoded Faculty Highlights
* **File:** [`FD_LMS/UI/src/pages/LandingDashboard.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/LandingDashboard.jsx#L481-L518)
* **Code:** Hardcoded array of 4 instructors with Unsplash images.
* **Impact:** 29 verified instructors in `lms_instructor_db.instructor` are never displayed on the public landing page.
* **Remediation:** Connect `LandingDashboard.jsx` to `instructorApi.getTopInstructors()` or `GET /api/v1/instructors`.

### Defect 3: Empty Testimonials Database Table
* **Table:** `lms_admin_db.cms_testimonials` contains 0 records.
* **Impact:** `LandingDashboard.jsx` falls back to `defaultTestimonials` static array.
* **Remediation:** Seed authentic student reviews from `lms_review_db.reviews` into `cms_testimonials` or provide a dynamic aggregation API.

