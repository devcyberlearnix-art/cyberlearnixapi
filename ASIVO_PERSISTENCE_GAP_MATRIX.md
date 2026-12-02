# ASIVO LMS — COMPLETE PERSISTENCE GAP MATRIX
## Architectural Maturity & Data Tier Classification Across All Platform Subsystems
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead

---

### Data Tier Classification Framework

To systematically evaluate the architecture of Asivo LMS, all platform data domains are classified into four persistence maturity tiers:
- **Tier 1: Fully Persisted (Authoritative PostgreSQL):** Data resides in PostgreSQL with strict ACID guarantees, entity mapping, transaction management, and durable host storage.
- **Tier 2: Partially Persisted (Schema Gaps / Volatile Assets):** Data resides in PostgreSQL or host disk, but lacks automated orphan cleanup, versioned migrations, or comprehensive relational mapping.
- **Tier 3: Fake Simulated / LocalStorage Business Data:** Data exists solely in browser client storage or simulated component state with fake success toasts; zero backend persistence.
- **Tier 4: Legacy / Dead Code Stores:** Deprecated helper scripts or storage mocks remaining in the repository but unreferenced by production build entrypoints.

---

### Comprehensive Subsystem Matrix

| Subsystem / Domain | Target Microservice | Authoritative PostgreSQL Database | Current Storage Mechanism | Persistence Maturity Tier | Risk Severity | Required Remediation |
| :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **User Authentication & Profiles** | `user-service` (Port 8091) | `lms_user_db` | PostgreSQL (`users`, `user_profiles`, `sessions`) | **Tier 1** | None | Operational |
| **Course & Curriculum Metadata** | `course-service` (Port 8083) | `lms_course_db` | PostgreSQL (`courses`, `sections`, `lectures`) | **Tier 1** | None | Operational |
| **Hero & Landing CMS** | `admin-service` (Port 8087) | `lms_admin_db` | PostgreSQL (`landing_pages`, `landing_page_revisions`) | **Tier 1** | None | Operational |
| **Admin System Settings** | `admin-service` (Port 8087) | `lms_admin_db` | PostgreSQL (`cms_site_settings`) | **Tier 1** | None | Operational |
| **Promotional Banners** | `course-service` & `admin-service` | `lms_course_db` | PostgreSQL (`banners`) | **Tier 1** | None | Operational |
| **Public Testimonials** | `admin-service` (Port 8087) | `lms_admin_db` | PostgreSQL (`cms_testimonials`) | **Tier 1** | None | Operational |
| **Cart & Commerce Checkout** | `cart-service` & `order-service` | `lms_cart_db`, `lms_order_db` | PostgreSQL (`cart_items`, `orders`, `order_item`) | **Tier 1** | None | Operational |
| **Payments & Transactions** | `payment-service` (Port 8085) | `lms_payment_db` | PostgreSQL (`payments`) | **Tier 1** | None | Operational |
| **Media Asset Storage** | `admin-service`, `user-service` | Host Disk (`uploads/`) | Host Docker Bind Mounts (`../uploads:/app/uploads`) | **Tier 2** | Low | Implement orphan asset garbage collector |
| **Instructor Profiles & Bios** | `instructor-service`, `user-service` | `lms_instructor_db` | Partially mapped; dynamic faculty augments titles in frontend | **Tier 2** | Low | Create instructor bio and headline table in `lms_instructor_db` |
| **Classroom Discussion Hub** | `review-service` / `course-service` | `lms_review_db` (Mismatched) | Hijacks `reviewApi`; falls back to `localStorage.getItem('lms_classroom_chat_*')` | **Tier 3** | **HIGH** | Build dedicated classroom discussion schema & WebSocket API |
| **Student Institutional Subscriptions**| `order-service` / `payment-service`| NONE | Fake simulation in `Subscription.jsx` (`setTimeout` + `lms_subscription`) | **Tier 3** | **HIGH** | Implement subscription plan, billing & invoice schema in PostgreSQL |
| **Guided Learning Paths** | `course-service` (Port 8083) | NONE | Hardcoded JavaScript array in `LandingDashboard.jsx` (`learningPaths`) | **Tier 3** | Medium | Create `learning_paths` and `path_courses` tables in `lms_course_db` |
| **Public Platform FAQs** | `admin-service` (Port 8087) | NONE | Hardcoded JavaScript array in `LandingDashboard.jsx` (`allFaqs`) | **Tier 3** | Medium | Create `cms_faqs` table and management UI in `admin-service` |
| **Legacy Course Store** | Frontend Dead Code | NONE | `utils/store.js` (`lms_courses`) | **Tier 4** | Low | Safely delete unused legacy file |
| **Legacy Order Store** | Frontend Dead Code | NONE | `services/orderService.js` (`lms_orders`) | **Tier 4** | Low | Safely delete unused legacy file |
