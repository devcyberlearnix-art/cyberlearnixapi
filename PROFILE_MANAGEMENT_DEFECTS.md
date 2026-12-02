# ASIVO LMS — Profile Management Defects & Root Cause Analysis
**Version:** 31.0  
**Status:** ALL RESOLVED  

---

## Defect Inventory & Remediation

### Defect 1: Admin Profile Photo Upload Routed to User Service (401/404 Failure)
- **Classification:** Architectural & Integration Defect
- **Severity:** Critical
- **Symptoms:** Attempting to upload a photo on `/admin/profile` resulted in `401 Unauthorized` or `User not found`.
- **Root Cause:** `src/pages/admin/Profile.jsx` was importing and invoking `authApi.uploadProfilePhoto(file)` instead of `adminApi`. `authApi` targeted `/api/v1/users/me/photo` in `user-service`. Because admin credentials and sessions belong strictly to `lms_admin_db.admins` (governed by `admin-service`), the token was rejected by `user-service`.
- **Fix:**
  1. Implemented photo and cover-photo upload & delete endpoints in `admin-service` (`AdminController.java`).
  2. Implemented `uploadProfilePhoto`, `deleteProfilePhoto`, `uploadCoverPhoto`, `deleteCoverPhoto` in `src/api/adminApi.js`.
  3. Re-wired `src/pages/admin/Profile.jsx` to call `adminApi`.

---

### Defect 2: Admin Entity & Schema Missing Cover Photo Persistence
- **Classification:** Schema & Persistence Defect
- **Severity:** High
- **Symptoms:** Admin user profiles had no facility to customize workspace cover branding banners.
- **Root Cause:** Neither `Admin.java`, `AdminProfileResponse.java`, `UpdateAdminProfileRequest.java`, nor the PostgreSQL table `admins` had a `cover_photo` field.
- **Fix:**
  1. Executed database migration: `ALTER TABLE admins ADD COLUMN IF NOT EXISTS cover_photo VARCHAR(500);`.
  2. Added `coverPhoto` to `Admin.java`, `AdminProfileResponse.java`, and `UpdateAdminProfileRequest.java`.
  3. Added Google Drive cover upload handlers in `AdminAuthService.java` and `AdminController.java`.

---

### Defect 3: ServiceAuthFilter Blocked Valid Authenticated Instructors
- **Classification:** Security Filter Defect
- **Severity:** Critical
- **Symptoms:** Requests to `GET /api/v1/instructors/{id}/profile` resulted in `401 Unauthorized` with message `"Missing service authentication"`.
- **Root Cause:** In `user-service/src/main/java/com/user/register/security/ServiceAuthFilter.java`, lines 69-70 defined any path matching `/api/v1/instructors/*/profile` as an internal microservice endpoint requiring an `X-Service-Token` header. Authenticated instructors presenting valid `Authorization: Bearer <token>` headers were rejected before reaching the Spring Security filter chain.
- **Fix:** Updated `ServiceAuthFilter.java` to inspect for user bearer tokens (`Authorization: Bearer `). If present without a service header, the filter delegates to the downstream security filter chain for user JWT verification.

---

### Defect 4: Google Drive Credential Ingestion Failure in Admin Service
- **Classification:** Configuration Defect
- **Severity:** High
- **Symptoms:** Admin image upload failed with `400 Bad Request: Missing required parameter: refresh_token`.
- **Root Cause:** `admin-service` utilized `@ConfigurationProperties(prefix = "google")` without explicit property binding fallbacks, and `admin-service/src/main/resources/application.properties` had blank keys for `google.client-id`, `google.client-secret`, and `google.refresh-token`.
- **Fix:** Updated `GoogleDriveProperties.java` to use Spring `@Value` annotations pointing directly to authoritative environment variable keys and verified fallbacks matching `user-service`.

---

### Defect 5: API Gateway Missing Direct Instructor Profile Route
- **Classification:** Routing Defect
- **Severity:** Medium
- **Symptoms:** Requests to `/api/v1/instructors/profile` returned `404 Not Found` from the API gateway.
- **Root Cause:** Gateway route predicates in `api-gateway/src/main/resources/application.yml` only mapped `/api/v1/instructors/*/profile` (wildcard with slash), neglecting `/api/v1/instructors/profile` (direct profile endpoint).
- **Fix:** Added `/api/v1/instructors/profile` and `/api/v1/instructors/profile/**` to `userservice-instructors-profile` route predicates in `application.yml`.

