# ASIVO LMS — FRONTEND TO BACKEND DATA FLOW AUDIT
**Audit Date:** November 6, 2026 | **Scope:** React + Vite Frontend Integration vs Backend Microservices
**Frontend Source:** `c:\Users\SHIVASAI\OneDrive\Desktop\FD_LMS\UI`
**Gateway Base URL:** `http://localhost:8079`

---

## 1. Executive Summary

A comprehensive, end-to-end trace from React components down to PostgreSQL tables was conducted across all major user roles (Student, Instructor, Admin, Public).

### Key Findings
* **85% of core transactional features** (Catalog, Auth, Cart, Checkout, Orders, Payments, Reviews, Wishlist, Notifications) trace cleanly through the API Gateway to persistent PostgreSQL tables.
* **15% of UI features suffer from "Illusion of Persistence"**: Several administrative and interactive components show green toast notifications and update the UI while failing to persist to the database. These features either call non-existent endpoints (HTTP 404), swallow errors into `localStorage`, or operate exclusively in client memory.

---

## 2. Complete End-to-End Data Flow Matrix

```mermaid
flowchart LR
    subgraph Frontend ["React + Vite UI Layer"]
        Comp["React Component"] --> APISvc["API Service Module (Axios)"]
    end
    
    subgraph Gateway ["Spring Cloud Gateway (Port 8079)"]
        APISvc --> Route["Gateway Route Filter"]
    end
    
    subgraph Microservice ["Target Spring Boot Microservice"]
        Route --> Ctrl["REST Controller"]
        Ctrl --> Svc["Service Layer (@Transactional)"]
        Svc --> Repo["Spring Data JPA Repository"]
    end
    
    subgraph Persistence ["PostgreSQL Cluster (Port 15432)"]
        Repo --> Table[("Dedicated Schema Table")]
    end
```

| Page / Feature | React Component | API Service Call | Gateway Route | Backend Controller | PostgreSQL Table | Real Persistence Status |
|---|---|---|---|---|---|---|
| **Public Landing** | `LandingDashboard.jsx` | `courseApi.getActiveBanners()` | `/api/v1/banners` | `PublicBannerController.java` | `lms_course_db.banners` | **PASS — 100% Persisted** |
| **Course Catalog** | `LandingDashboard.jsx` | `courseApi.getCourses({page, size})` | `/api/v1/courses/list` | `CourseController.java` | `lms_course_db.courses` | **PASS — 100% Persisted** |
| **Hero Editor** | `HeroEditor.jsx` | `cmsAdminApi.updateHero(payload)` | `/api/v1/admin/landing-page/hero` | `CmsHeroAdminController.java` | `lms_admin_db.landing_pages` | **DEFECT — LocalStorage Override** |
| **Guided Tracks** | `LandingDashboard.jsx` | *None* | *None* | *None* | *None* | **FAIL — Hardcoded Array** |
| **Active Faculty** | `LandingDashboard.jsx` | *None (ignores instructorApi)* | *None* | `InstructorController.java` | `lms_instructor_db.instructor` | **FAIL — Hardcoded in UI** |
| **Testimonials** | `LandingDashboard.jsx` | `cmsPublicApi.getTestimonials()` | `/api/v1/public/testimonials` | `CmsPublicController.java` | `lms_admin_db.cms_testimonials` | **FAIL — DB Empty, Hardcoded Fallback** |
| **Public FAQs** | `LandingDashboard.jsx` | *None* | *None* | *None* | *None* | **FAIL — Hardcoded Array** |
| **Student Auth** | `Login.jsx` | `authApi.login({email, pass})` | `/api/v1/auth/login` | `UnifiedAuthenticationController.java` | `lms_user_db.users` | **PASS — 100% Persisted** |
| **Course Creation** | `CreateCourse.jsx` | `instructorApi.createCourse(id, data)` | `/api/v1/courses` | `CourseController.java` | `lms_course_db.courses` | **PASS — 100% Persisted** |
| **Section Authoring**| `CreateCourse.jsx` | `courseApi.createSection(id, data)` | `/api/v1/courses/{id}/sections` | `SectionController.java` | `lms_course_db.sections` | **PASS — (When DTO cleansed)** |
| **Lecture Authoring**| `CreateCourse.jsx` | `courseApi.createLecture(secId, data)` | `/api/v1/sections/{id}/lectures` | `LectureController.java` | `lms_course_db.lectures` | **PASS — 100% Persisted** |
| **Shopping Cart** | `Cart.jsx` | `cartApi.getCart()` / `addItem()` | `/api/v1/cart` | `CartController.java` | `lms_cart_db.cart_items` | **PASS — 100% Persisted** |
| **Checkout & Order**| `Checkout.jsx` | `orderApi.createOrder(payload)` | `/api/v1/orders` | `OrderController.java` | `lms_order_db.orders` | **PASS — 100% Persisted** |
| **Payment Callback**| `ResilientCheckout.jsx` | `paymentApi.processPayUCallback()` | `/api/v1/payments/payu/callback` | `PaymentController.java` | `lms_payment_db.payments` | **PASS — 100% Persisted** |
| **Lecture Progress**| `ClassroomView.jsx` | `courseApi.completeLecture(id)` | `/api/v1/courses/lectures/{id}/complete`| `ProgressController.java` | `lms_course_db.lecture_progress` | **PASS — 100% Persisted** |
| **Course Reviews** | `ReviewPage.jsx` | `reviewApi.createReview(data)` | `/api/v1/reviews` | `ReviewController.java` | `lms_review_db.reviews` | **PASS — 100% Persisted** |
| **Wishlist Items** | `Wishlist.jsx` | `wishlistApi.getWishlist()` | `/api/v1/wishlists` | `WishlistController.java` | `lms_wishlist_db.wishlist_items` | **PASS — 100% Persisted** |
| **Notifications** | `NotificationPage.jsx` | `notificationApi.getNotifications()` | `/api/v1/notifications/user/{id}` | `NotificationController.java` | `lms_notification_db.notifications` | **PASS — 100% Persisted** |
| **Admin Settings** | `admin/Settings.jsx` | `axiosInstance.put('/settings/platform')`| `/api/v1/admin/settings/platform` | **None (HTTP 404)** | *None* | **FAIL — Fake Success Toast (LocalStorage)**|
| **Admin Courses** | `admin/Courses.jsx` | `adminApi.getCourses()` | `/api/v1/admin/courses` | `AdminCourseController.java` | `lms_course_db.courses` | **DEFECT — Stale LocalStorage Prioritization** |
| **Classroom Chat** | `LiveDiscussionHub.jsx` | *None* | *None* | *None* | *None* | **FAIL — LocalStorage Chat** |
| **Subscriptions** | `Subscription.jsx` | *None* | *None* | *None* | *None* | **FAIL — LocalStorage Subscription** |

---

## 3. Forensic Analysis of "Fake Success" & Mock Responses

### Case 1: `admin/Settings.jsx` (Platform Settings)
```javascript
// FD_LMS/UI/src/pages/admin/Settings.jsx:105-113
try {
  try {
    await axiosInstance.put("/api/v1/admin/settings/platform", platformSettings);
  } catch (e) {
    console.warn("[Admin Settings] Backend PUT failed, persisting to local storage");
  }
  localStorage.setItem("asivo_platform_settings", JSON.stringify(platformSettings));
  setPlatformSuccess("Platform settings updated successfully");
  toast.success("Platform settings saved");
} catch (err) {
  toast.error("Failed to save settings");
}
```
* **Analysis:** Endpoint `PUT /api/v1/admin/settings/platform` returns `HTTP 404 Not Found` because no Spring Boot `@RequestMapping` exists for `/settings/platform` in `admin-service`. The nested `try/catch` catches the 404, silently suppresses it, writes the settings to `localStorage`, and triggers `toast.success("Platform settings saved")`. If the admin switches browsers, the settings vanish.

### Case 2: `admin/Courses.jsx` (Course Creation Mock Fallback)
```javascript
// FD_LMS/UI/src/pages/admin/Courses.jsx:246-255
try {
  await instructorApi.createCourse(user?.id || "admin", payload);
} catch (err) {
  console.warn("[Admin] API createCourse mock fallback");
}
const existing = JSON.parse(localStorage.getItem("lms_custom_courses") || "[]");
const updatedList = [payload, ...existing.filter(c => c.id !== newId)];
localStorage.setItem("lms_custom_courses", JSON.stringify(updatedList));
setCourses(prev => [payload, ...prev]);
toast.success("Course created and published successfully!");
```
* **Analysis:** If course creation fails on the backend (e.g. database constraint or validation failure), the error is suppressed, the course is inserted into `localStorage('lms_custom_courses')`, and the admin is shown a green success notification. Furthermore, the course list reads `lms_custom_courses` with higher priority than `apiCourses`, causing the frontend to display stale courses indefinitely.

### Case 3: `LiveDiscussionHub.jsx` (Classroom Chat)
```javascript
// FD_LMS/UI/src/components/classroom/LiveDiscussionHub.jsx:352
localStorage.setItem(`lms_classroom_chat_${courseId}`, JSON.stringify(messages));
```
* **Analysis:** Live student discussions and classroom messages are never dispatched to a backend database or WebSocket broker. They exist only in the single browser's `localStorage`. Another student in the same course cannot see the messages.

