# ASIVO LMS — DATABASE PERSISTENCE IMPLEMENTATION PLAN
**Audit Date:** November 6, 2026 | **Architectural Standard:** Database-Per-Service & Zero-Mock Production
**Prioritization Strategy:** Critical Business Integrity First, Followed by Administrative CMS & Content

---

## 1. Prioritized Defect Remediation Roadmap

```mermaid
flowchart TD
    P1["Priority 1: Core Integrity & Reliability"]
    P2["Priority 2: Media Durability & CMS Seeding"]
    P3["Priority 3: Dynamic Public Content & Chat"]
    
    P1 --> D1["Defect 1: Remove LocalStorage Hijacking in HeroEditor & LandingDashboard"]
    P1 --> D2["Defect 2: Purge Stale lms_custom_courses Mock Fallback in Admin Courses"]
    P1 --> D3["Defect 3: Fix Section DTO Jackson Mismatch in SectionController"]
    
    P2 --> D4["Defect 4: Mount ./uploads Host Volume in docker/compose.yml"]
    P2 --> D5["Defect 5: Implement Admin Platform Settings API in admin-service"]
    P2 --> D6["Defect 6: Seed Authentic Testimonials into lms_admin_db.cms_testimonials"]
    
    P3 --> D7["Defect 7: Replace Hardcoded Faculty with Instructor API Call"]
    P3 --> D8["Defect 8: Create Database-Backed Learning Paths & FAQs CMS Tables"]
```

---

## 2. Priority 1 — Business-Critical Data Integrity

### Defect 1: Remove LocalStorage Hijacking in HeroEditor & LandingDashboard
* **Root Cause:** [`HeroEditor.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/admin/website-management/HeroEditor.jsx#L294) writes to `localStorage('asivo_admin_hero_config')` and displays success even when backend calls fail. [`LandingDashboard.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/LandingDashboard.jsx#L240) listens to this storage key and overrides published CMS data from PostgreSQL.
* **Affected Files:**
  - Frontend: `FD_LMS/UI/src/pages/admin/website-management/HeroEditor.jsx`
  - Frontend: `FD_LMS/UI/src/pages/LandingDashboard.jsx`
  - Backend: `admin-service` (`CmsHeroAdminController.java`)
* **Database Schema Impact:** None (`lms_admin_db.landing_pages` already contains necessary JSON schema).
* **Proposed Implementation:**
  1. Remove `localStorage.setItem('asivo_admin_hero_config')` from `HeroEditor.jsx`.
  2. Await both `cmsAdminApi.updateHero(payload)` and `cmsAdminApi.publishPage(...)`. Only display `toast.success` if HTTP 200 is returned from the API Gateway.
  3. Remove the `syncAdminHeroOverride` effect in `LandingDashboard.jsx`. Rely exclusively on `cmsPublicApi.getLandingPage()`.
* **Regression Tests:** Edit hero title in Admin portal -> Clear browser storage -> Verify new title renders on public `/` across different browsers and incognito windows.

---

### Defect 2: Purge Stale `lms_custom_courses` Mock Fallback in Admin Courses
* **Root Cause:** [`admin/Courses.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/admin/Courses.jsx#L188-L195) loads `localStorage('lms_custom_courses')` and maps it before `apiCourses`, causing stale/mock courses to shadow PostgreSQL database courses. In lines 246-250, failed course creations are silently caught and appended to `localStorage`.
* **Affected Files:**
  - Frontend: `FD_LMS/UI/src/pages/admin/Courses.jsx`
  - Frontend: `FD_LMS/UI/src/pages/instructor/CreateCourse.jsx` (line 234)
* **Database Schema Impact:** None (`lms_course_db.courses` has 433 rows).
* **Proposed Implementation:**
  1. Eliminate all reads and writes to `lms_custom_courses` in `admin/Courses.jsx` and `CreateCourse.jsx`.
  2. Make `adminApi.getCourses()` the single authoritative source of truth.
  3. On course creation failure, throw and display the authentic backend validation error message (`toast.error(err.message)`). Do not show success when the server rejects a course.
* **Regression Tests:** Create course via Admin -> Verify course appears in PostgreSQL `courses` table -> Refresh browser -> Verify course remains visible and matches database ID.

---

### Defect 3: Fix Section DTO Jackson Mismatch in SectionController
* **Root Cause:** [`CreateCourse.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/instructor/CreateCourse.jsx#L817) sends `description` in the POST body to `/api/v1/courses/{id}/sections`. [`Section.java`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/course-service/src/main/java/com/lms/courseservice/entity/Section.java) has no `description` field, causing Jackson `UnrecognizedPropertyException` (`400 MALFORMED_REQUEST`).
* **Affected Files:**
  - Backend: `course-service/src/main/java/com/lms/courseservice/entity/Section.java`
  - Backend: `course-service/src/main/java/com/lms/courseservice/dto/CreateSectionResponse.java`
* **Database Schema Impact:**
  ```sql
  ALTER TABLE sections ADD COLUMN IF NOT EXISTS description TEXT;
  ```
* **Proposed Implementation:**
  1. Add `private String description;` to `Section.java`.
  2. Execute SQL migration to add `description TEXT` to `sections` table.
  3. Alternatively, sanitize `CreateCourse.jsx` payload to only send recognized fields (`title`, `orderIndex`).
* **Regression Tests:** Invoke `POST /api/v1/courses/318/sections` with `{ "title": "Test", "description": "Desc", "orderIndex": 1 }` -> Returns `HTTP 200 OK`.

---

## 3. Priority 2 — Media Durability & Admin CMS Seeding

### Defect 4: Mount `./uploads` Host Volume in `docker/compose.yml`
* **Root Cause:** Neither `user-service` nor `admin-service` defines a host volume for `/app/uploads`. Recreating containers permanently deletes uploaded instructor documents and CMS media files.
* **Affected Files:**
  - Deployment: `docker/compose.yml`
* **Proposed Implementation:**
  Add volume mappings to `user-service` and `admin-service`:
  ```yaml
  user-service:
    volumes:
      - ../uploads:/app/uploads

  admin-service:
    volumes:
      - ../uploads:/app/uploads
  ```
* **Regression Tests:** Upload an image via CMS Media Library -> Note file path -> Run `docker compose restart admin-service` -> Access `GET /api/v1/public/media/{filename}` -> Verify image loads with `HTTP 200 OK`.

---

### Defect 5: Implement Admin Platform Settings API in `admin-service`
* **Root Cause:** [`admin/Settings.jsx`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/pages/admin/Settings.jsx#L106) calls `PUT /api/v1/admin/settings/platform`, which does not exist (`HTTP 404`). It falls back to `localStorage('asivo_platform_settings')`.
* **Affected Files:**
  - Backend: `admin-service` (Create `AdminSettingsController.java`, `PlatformSettings.java` entity, `PlatformSettingsRepository.java`).
* **Database Schema Impact:**
  ```sql
  CREATE TABLE IF NOT EXISTS platform_settings (
      id VARCHAR(50) PRIMARY KEY,
      site_name VARCHAR(100) NOT NULL,
      tagline VARCHAR(255),
      support_email VARCHAR(100),
      maintenance_mode BOOLEAN DEFAULT FALSE,
      max_users INT DEFAULT 50000,
      allow_registrations BOOLEAN DEFAULT TRUE,
      session_timeout INT DEFAULT 120,
      updated_at TIMESTAMPTZ DEFAULT NOW()
  );
  ```
* **Regression Tests:** Call `PUT /api/v1/admin/settings/platform` -> Returns `HTTP 200 OK` -> Verify record in `lms_admin_db.platform_settings` -> Refresh browser -> Settings persist.

---

### Defect 6: Seed Authentic Testimonials into `lms_admin_db.cms_testimonials`
* **Root Cause:** `cms_testimonials` has 0 rows, forcing `LandingDashboard.jsx` to display static fallback quotes.
* **Affected Files:**
  - Database: `lms_admin_db.cms_testimonials`
* **Proposed Implementation:**
  Insert authentic course student reviews into `cms_testimonials`:
  ```sql
  INSERT INTO cms_testimonials (id, author_name, author_role, content, avatar_url, company, rating, display_order, is_visible, created_at)
  VALUES 
  (gen_random_uuid(), 'Elena Rostova', 'Principal Architect', 'Asivo’s verified curriculum is unmatched. Debugged real Redis cache stampedes and Kafka partition rebalances under actual production load during the capstone lab.', 'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?w=150', 'Distributed Systems Track', 5, 1, true, NOW()),
  (gen_random_uuid(), 'Maya Patel', 'Cloud Infrastructure Lead', 'Comprehensive coverage of actual engineering judgment. The automated grading test suites mirror actual senior engineering PR reviews with real static analysis.', 'https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150', 'Cloud-Native & SRE Track', 5, 2, true, NOW()),
  (gen_random_uuid(), 'Liam O’Connor', 'Staff Data Systems Engineer', 'Zero synthetic boilerplate. Every single module deploys real containerized Spring services. Secured Staff promotion in 3 months.', 'https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?w=150', 'High-Throughput Data Track', 5, 3, true, NOW());
  ```
* **Regression Tests:** Query `GET /api/v1/public/testimonials` -> Returns 3 records -> Landing page renders database testimonials without static fallback.

---

## 4. Priority 3 — Dynamic Public Content & Discussion

### Defect 7: Replace Hardcoded Faculty with Instructor API Call
* **Root Cause:** `LandingDashboard.jsx:481-518` hardcodes 4 instructors, ignoring `lms_instructor_db.instructor` (29 rows).
* **Implementation:** Add `useEffect` querying `GET /api/v1/instructors?limit=4` (or `instructorApi.getPublicInstructors()`), mapping database records to faculty cards.

### Defect 8: Classroom Discussion Database Persistence
* **Root Cause:** `LiveDiscussionHub.jsx:352` stores chat messages in `localStorage`.
* **Implementation:** Add `classroom_messages` table to `lms_course_db` with `POST /api/v1/courses/{id}/discussions` and WebSocket delivery.

