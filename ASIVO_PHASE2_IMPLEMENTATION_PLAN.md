# ASIVO LMS — PHASE 2 IMPLEMENTATION PLAN & ROADMAP
## Prioritized Architectural Roadmap for Classroom Discussion, Subscriptions, Learning Paths & Migrations
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead

---

### Implementation Phases & Priorities

```
Phase 2.1: Classroom Discussion Engine (Sprint 1)
  ├── 1. Database Schema & JPA Entities in lms_course_db
  ├── 2. Spring Boot Discussion Controllers & Services
  ├── 3. WebSocket STOMP Real-Time Pub/Sub
  └── 4. LiveDiscussionHub.jsx Integration (Remove localStorage)

Phase 2.2: Institutional Subscription Platform (Sprint 2)
  ├── 1. Subscription Schema in lms_order_db & lms_payment_db
  ├── 2. Recurring Payment Webhook Integration (PayU)
  ├── 3. Access Control Gatekeeper in API Gateway
  └── 4. Subscription.jsx Real Checkout Integration

Phase 2.3: Dynamic Learning Paths & Public FAQs CMS (Sprint 3)
  ├── 1. Learning Paths & FAQs Schema in lms_course_db & lms_admin_db
  ├── 2. Admin Management Interfaces (Website Management Hub)
  └── 3. Dynamic Rendering in LandingDashboard.jsx

Phase 2.4: Clean Code & Legacy Store Elimination (Sprint 4)
  ├── 1. Delete utils/store.js & services/orderService.js
  ├── 2. Refactor ProfileDropdown.jsx Notification Badges
  └── 3. Deploy Media Orphan Cleanup Scheduled Job

Phase 2.5: Flyway Database Migration Rollout (Sprint 5)
  ├── 1. Baseline all 12 Microservices in Flyway
  └── 2. Enforce ddl-auto=validate in Production Compose
```

---

### Detailed Sprint Breakdown

#### Sprint 1: Classroom Discussion Engine
- **Objective:** Replace fake `localStorage.getItem('lms_classroom_chat_*')` with real multi-tenant lecture Q&A.
- **Tasks:**
  1. Create tables: `lecture_discussions`, `discussion_replies`, `discussion_upvotes` in `lms_course_db`.
  2. Implement `LectureDiscussionController.java` and `LectureDiscussionService.java` in `course-service`.
  3. Support thread pinning, resolution status, and instructor-certified answers.
  4. Update `LiveDiscussionHub.jsx` to consume `discussionApi.getLectureDiscussions(courseId, lectureId)`.
  5. Delete all `lms_classroom_chat_` reads and writes.

#### Sprint 2: Institutional Subscription Tier Platform
- **Objective:** Transform `Subscription.jsx` simulated `setTimeout` into genuine automated billing.
- **Tasks:**
  1. Add `subscription_plans` seed table to `lms_order_db`.
  2. Create `user_subscriptions` table tracking billing cycle start/end dates.
  3. Expose `POST /api/v1/subscriptions/subscribe` in `order-service`.
  4. Implement webhook callback in `payment-service` to automatically activate or revoke subscriptions.
  5. Connect `Subscription.jsx` to redirect to PayU checkout modal.

#### Sprint 3: Dynamic Learning Paths & Public FAQs CMS
- **Objective:** Remove hardcoded `learningPaths` and `allFaqs` from `LandingDashboard.jsx`.
- **Tasks:**
  1. Create `cms_learning_paths` and `cms_faqs` in `lms_admin_db`.
  2. Implement admin endpoints for creating, editing, reordering, and deleting learning paths and FAQs.
  3. Expose public endpoints: `GET /api/v1/public/learning-paths` and `GET /api/v1/public/faqs`.
  4. Update `LandingDashboard.jsx` to fetch dynamic data via `cmsPublicApi`.

#### Sprint 4: Code Sanitation & Orphan Asset Cleanup
- **Tasks:**
  1. Safely remove unreferenced legacy files `FD_LMS/UI/src/utils/store.js` and `FD_LMS/UI/src/services/orderService.js`.
  2. Implement Spring `@Scheduled(cron = "0 0 3 * * ?")` job in `admin-service` to scan `uploads/cms` and delete unreferenced media assets whose IDs no longer exist in `landing_pages`, `landing_page_revisions`, or `banners`.
  3. Refactor `ProfileDropdown.jsx` to fetch unread notification counts from `notification-service` instead of mock client arrays.

#### Sprint 5: Database Migration Pipeline
- **Tasks:**
  1. Integrate Flyway into `build.gradle` for all 12 microservices.
  2. Create `V1__initial_baseline.sql` across all services.
  3. Switch `spring.jpa.hibernate.ddl-auto` to `validate` across production Docker profiles.
  4. Verify zero downtime migration capability during automated CI/CD pipeline runs.
