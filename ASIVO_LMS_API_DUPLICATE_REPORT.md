# ASIVO LMS — API DUPLICATE & ALIAS FORENSIC REPORT

**Date:** 2026-11-05  
**Platform:** Asivo LMS Backend Architecture  

---

## 1. Classification Overview

To maintain zero accidental request duplicates in the Insomnia collection, every endpoint across all 83 controllers was evaluated and classified into 5 categories:

- **Category A: Exact Duplicates** (Same HTTP method + identical path in same or multiple controller files).
- **Category B: Intentional Gateway Aliases** (Different URL paths that route to the same business capability for client compatibility).
- **Category C: Similar Functionality but Different API** (Endpoints that serve related resources but have different permissions or roles).
- **Category D: Conflicting Mappings** (Overlapping route predicates or path clashes).
- **Category E: Deprecated or Intentionally Unused APIs** (Superseded legacy endpoints).

---

## 2. Category A: Exact Duplicates (7)

- **`GET /api/v1/admin/profile`**:
  - Controller 1: `admin-service/AdminController.updateProfile`
  - Controller 2: `admin-service/AdminController.getProfile`
- **`POST /api/v1/payments/callback/success`**:
  - Controller 1: `payment-service/PaymentController.successCallback`
  - Controller 2: `payment-service/PaymentController.successCallbackJson`
- **`POST /api/v1/payments/callback/failure`**:
  - Controller 1: `payment-service/PaymentController.failureCallback`
  - Controller 2: `payment-service/PaymentController.failureCallbackJson`
- **`POST /api/v1/instructors/applications`**:
  - Controller 1: `user-service/InstructorController.applyForInstructor`
  - Controller 2: `user-service/InstructorController.applyForInstructorJson`
- **`GET /api/v1/instructors/profile`**:
  - Controller 1: `user-service/InstructorProfileController.getMyInstructorProfile`
  - Controller 2: `user-service/InstructorProfileController.updateInstructorProfile`
- **`POST /api/v1/auth/register`**:
  - Controller 1: `user-service/RegistrationController.registerJson`
  - Controller 2: `user-service/RegistrationController.registerMultipart`
- **`POST /api/v1/auth/register`**:
  - Controller 1: `user-service/RegistrationController.registerJson`
  - Controller 2: `user-service/RegistrationController.registerFormUrlEncoded`

---

## 3. Category B: Intentional Gateway Aliases (12)

| HTTP Method | Canonical Endpoint | Gateway Alias | Service | Rationale |
|:---:|---|---|---|---|
| `GET` | `/api/v1/admin/banners/{bannerId}` | `/api/v1/admin/banners/{id}` | `course-service` | B. Intentional gateway alias |
| `PUT` | `/api/v1/admin/banners/{bannerId}` | `/api/v1/admin/banners/{id}` | `course-service` | B. Intentional gateway alias |
| `PATCH` | `/api/v1/admin/banners/{bannerId}` | `/api/v1/admin/banners/{id}` | `course-service` | B. Intentional gateway alias |
| `PATCH` | `/api/v1/admin/banners/{bannerId}/status` | `/api/v1/admin/banners/{id}/status` | `course-service` | B. Intentional gateway alias |
| `DELETE` | `/api/v1/admin/banners/{bannerId}` | `/api/v1/admin/banners/{id}` | `course-service` | B. Intentional gateway alias |
| `POST` | `/api/v1/admin/banners/{bannerId}/restore` | `/api/v1/admin/banners/{id}/restore` | `course-service` | B. Intentional gateway alias |
| `GET` | `/api/v1/admin/banners/{bannerId}/analytics` | `/api/v1/admin/banners/{id}/analytics` | `course-service` | B. Intentional gateway alias |
| `GET` | `/api/v1/courses/{id}` | `/api/v1/courses/{courseId}` | `instructor-service` | B. Intentional gateway alias |
| `DELETE` | `/api/v1/admin/reviews/{id}` | `/api/v1/admin/reviews/{reviewUuid}` | `review-service` | B. Intentional gateway alias |
| `GET` | `/api/v1/progress/courses/{courseId}` | `/api/v1/progress/course/{id}` | `course-service` | B. Intentional gateway alias (singular/plural course progress lookup) |
| `POST` | `/api/v1/auth/login` | `/api/v1/admin/login` | `user-service / admin-service` | C. Similar functionality but different role-specific authentication flow |
| `GET` | `/api/v1/banners` | `/api/v1/admin/banners` | `course-service` | C. Similar functionality (public active banners vs administrative banner management) |

---

## 4. Category C: Similar Functionality but Different Role Contexts

| Endpoint 1 | Endpoint 2 | Distinction & Authorization |
|---|---|---|
| `POST /api/v1/auth/login` | `POST /api/v1/admin/login` | Public Student/Instructor authentication vs Protected Admin/Sub-Admin login requiring administrative security filter. |
| `GET /api/v1/banners` | `GET /api/v1/admin/banners` | Public cached hero banners for landing page vs Admin banner CRUD with metrics and scheduling. |
| `GET /api/v1/reviews/course/{id}` | `GET /api/admin/reviews` | Public/Student course review retrieval vs Admin moderation dashboard with hide/unhide capabilities. |

---

## 5. Category E: Deprecated / Superseded Endpoints

| Deprecated Endpoint | Canonical Replacement | Reason for Deprecation |
|---|---|---|
| `PUT /api/v1/cart/{itemId}` | `POST /api/v1/cart` (Add) / `DELETE /api/v1/cart/{id}` | Digital courseware entitlements are single-unit purchases; quantity modifications do not apply. |
| `GET /api/v1/admin/settings/platform` | `GET /api/v1/admin/site-settings` | Replaced by unified system site configuration endpoint. |
| `GET /api/v1/admin/settings/payment` | `GET /api/v1/admin/site-settings` | Replaced by unified system site configuration endpoint. |
| `GET /api/v1/admin/settings/notifications` | `GET /api/v1/admin/site-settings` | Replaced by unified system site configuration endpoint. |

---

## 6. Retention Strategy

In the canonical Insomnia collection ([`ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json)), **one canonical, verified request** is preserved for each unique business operation, eliminating duplicate clutter while retaining 100% functional test coverage.
