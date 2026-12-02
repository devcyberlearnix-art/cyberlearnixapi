# ASIVO LMS — Profile Management API Audit Report
**Version:** 31.0  
**Scope:** Admin & Instructor Profile Management  
**Environment:** Docker Microservices Architecture (`admin-service:8087`, `user-service:8091`, `api-gateway:8079`, `postgres:15432`)

---

## 1. Executive Summary

A comprehensive architectural and endpoint audit was conducted across the backend microservices and frontend web portal for **ADMIN** and **INSTRUCTOR** user personas. 

### Key Audit Findings:
1. **Architectural Separation**:
   - **Admin Identity & Profiles**: Owned by `admin-service:8087` and persisted in `lms_admin_db.admins`. Root administrator: `dev.cyberlearnix@gmail.com` with role `MAIN_ADMIN`. Admins authenticate via `POST /api/v1/admin/login` and receive HS384 JWT tokens.
   - **Instructor Identity & Profiles**: Owned by `user-service:8091` and persisted in `lms_user_db.users`. Instructors authenticate via `POST /api/v1/auth/login` and receive HS256 JWT tokens.
2. **Prior Gaps Discovered**:
   - `admin-service`: The `Admin` entity and table lacked a `cover_photo` column. Profile photo upload endpoints were absent from `AdminController`.
   - `user-service`: `ServiceAuthFilter` intercepted `/api/v1/instructors/*/profile`, expecting microservice internal tokens and erroneously rejecting authenticated user JWTs.
   - Frontend `Profile.jsx` (Admin): Previously dispatched profile photo uploads to `authApi.uploadProfilePhoto` (`user-service`), which rejected admin requests as unauthenticated because admin tokens are signed for `admin-service`.

---

## 2. API Capability Inventory & Audit Matrix

| Persona | Capability | HTTP Method | Endpoint URL | Owning Service | Database Entity | Audit Status | Resolution / Implementation |
|---|---|---|---|---|---|---|---|
| **Admin** | Get current profile | `GET` | `/api/v1/admin/me` | `admin-service` | `lms_admin_db.admins` | Working | Reused & enhanced with cover photo |
| **Admin** | Update profile info | `PUT` | `/api/v1/admin/me` | `admin-service` | `lms_admin_db.admins` | Working | Reused; added `mobileNumber`, `coverPhoto` |
| **Admin** | Upload profile photo | `POST` / `PUT` | `/api/v1/admin/me/photo` | `admin-service` | `lms_admin_db.admins` | Missing | Implemented via `GoogleDriveService` |
| **Admin** | Delete profile photo | `DELETE` | `/api/v1/admin/me/photo` | `admin-service` | `lms_admin_db.admins` | Missing | Implemented with nullification & audit |
| **Admin** | Upload cover photo | `POST` / `PUT` | `/api/v1/admin/me/cover-photo` | `admin-service` | `lms_admin_db.admins` | Missing | Implemented via `GoogleDriveService` |
| **Admin** | Delete cover photo | `DELETE` | `/api/v1/admin/me/cover-photo` | `admin-service` | `lms_admin_db.admins` | Missing | Implemented with nullification & audit |
| **Instructor** | Get current profile | `GET` | `/api/v1/users/me` | `user-service` | `lms_user_db.users` | Working | Reused & validated |
| **Instructor** | Get profile alias | `GET` | `/api/v1/instructors/profile` | `user-service` | `lms_user_db.users` | Broken (401/404) | Fixed `ServiceAuthFilter` & gateway routing |
| **Instructor** | Update profile info | `PUT` | `/api/v1/users/me` | `user-service` | `lms_user_db.users` | Working | Reused; added `coverPhoto` support |
| **Instructor** | Upload profile photo | `POST` / `PUT` | `/api/v1/users/me/photo` | `user-service` | `lms_user_db.users` | Working | Reused Google Drive upload pipeline |
| **Instructor** | Delete profile photo | `DELETE` | `/api/v1/users/me/photo` | `user-service` | `lms_user_db.users` | Working | Reused & verified |
| **Instructor** | Upload cover photo | `POST` / `PUT` | `/api/v1/users/me/cover-photo` | `user-service` | `lms_user_db.users` | Working | Reused Google Drive upload pipeline |
| **Instructor** | Delete cover photo | `DELETE` | `/api/v1/users/me/cover-photo` | `user-service` | `lms_user_db.users` | Working | Reused & verified |

---

## 3. Database Schema Audit & Migrations

### A. Admin Database (`lms_admin_db`)
- Executed:
  ```sql
  ALTER TABLE admins ADD COLUMN IF NOT EXISTS cover_photo VARCHAR(500);
  ```
- Result: Added persistence for workspace branding cover images up to 500 characters (Google Drive CDN URLs).

### B. User Database (`lms_user_db`)
- Executed:
  ```sql
  ALTER TABLE users ALTER COLUMN profile_photo TYPE VARCHAR(500);
  ALTER TABLE users ALTER COLUMN cover_photo TYPE VARCHAR(500);
  ```
- Result: Ensures Google Drive viewable URLs are stored without column truncation errors.

