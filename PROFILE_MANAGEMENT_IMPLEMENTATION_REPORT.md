# ASIVO LMS — Profile Management Implementation Report
**Version:** 31.0  
**Status:** COMPLETE & VERIFIED  

---

## 1. Architecture & Design Principles

The profile management subsystem adheres to strict domain separation between administrative staff and instructional personnel:

### Admin Profile Flow
- **Domain:** `admin-service` (port 8087)
- **Database:** `lms_admin_db.admins`
- **Security:** Standard Admin Bearer JWT (role `MAIN_ADMIN` or `SUB_ADMIN`)
- **Storage:** Google Drive Storage API (`GoogleDriveService.java`)
- **Key Endpoints:**
  - `GET /api/v1/admin/me`: Retrieves admin attributes, role, profile photo, and cover photo.
  - `PUT /api/v1/admin/me`: Modifies name, mobile number, preferred language, and geographical location.
  - `POST /api/v1/admin/me/photo`: Uploads new profile photo to Google Drive with public read permissions.
  - `DELETE /api/v1/admin/me/photo`: Removes profile photo from entity.
  - `POST /api/v1/admin/me/cover-photo`: Uploads workspace cover banner to Google Drive.
  - `DELETE /api/v1/admin/me/cover-photo`: Removes cover banner from entity.

### Instructor Profile Flow
- **Domain:** `user-service` (port 8091)
- **Database:** `lms_user_db.users`
- **Security:** Unified User Bearer JWT (role `INSTRUCTOR`)
- **Storage:** Google Drive Storage API (`GoogleDriveService.java`)
- **Key Endpoints:**
  - `GET /api/v1/users/me` & `GET /api/v1/instructors/profile`: Retrieves instructor user attributes, skills, bio, photos.
  - `PUT /api/v1/users/me`: Updates instructor profile and bio attributes.
  - `PUT /api/v1/users/me/photo` & `POST /api/v1/instructors/profile/photo`: Uploads avatar image.
  - `DELETE /api/v1/users/me/photo`: Clears avatar image.
  - `PUT /api/v1/users/me/cover-photo` & `POST /api/v1/instructors/profile/cover-photo`: Uploads cover banner.
  - `DELETE /api/v1/users/me/cover-photo`: Clears cover banner.

---

## 2. Frontend Implementation & UI Components

### A. Admin Profile (`src/pages/admin/Profile.jsx`)
- Complete redesign conforming to Asivo's **Ink & Onyx** design system:
  - Deep onyx container surfaces (`#0F0F13`, `#14141B`) with zinc borders (`#27272A`).
  - Warm gold accent tokens (`#C5A880`) for actions, highlights, and avatar badges.
- **Cover Photo Banner:**
  - 16:9 responsive header banner.
  - Direct file picker trigger for uploading and replacing cover photos.
  - Delete action to remove existing cover banners.
- **Profile Photo Avatar:**
  - Overlapping avatar placement with smooth shadow and borders.
  - Direct upload trigger supporting JPG, PNG, and WebP up to 10MB.
  - Remove photo trigger.
- **Editable Attributes:**
  - First Name, Last Name, Mobile Number, Preferred Language, City, State, Country.
  - Live optimistic updates and full page reload persistence verification.
- **API Client:**
  - Direct integration with `adminApi.js` preventing cross-service credential leakage.

### B. Instructor Profile (`src/pages/student/ProfileWorkspace.jsx`)
- Fully integrated with `instructorApi.js` and `authApi.js`.
- Routed on both `/profile` and `/instructor/profile` within the instructor protected route hierarchy.
- Direct support for profile photo and cover photo customization.

