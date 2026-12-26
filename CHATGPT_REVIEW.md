# ASIVO LMS — Google Drive OAuth 401 Upload Fix Review

## 1. Root Cause
1. **Primary OAuth Client Mismatch (`401 unauthorized_client`)**:
   - The Docker Compose environment (`docker-compose.yaml` + `docker/.env`) provides both generic login OAuth credentials (`GOOGLE_CLIENT_ID` / `GOOGLE_CLIENT_SECRET`) and dedicated Google Drive OAuth credentials (`GOOGLE_DRIVE_CLIENT_ID` / `GOOGLE_DRIVE_CLIENT_SECRET`), along with `GOOGLE_REFRESH_TOKEN` and `GOOGLE_FOLDER_ID`.
   - `course-service/src/main/resources/application.properties` and `instructor-service/src/main/resources/application.properties` bound `google.client-id` and `google.client-secret` exclusively to `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`.
   - As a result, `course-service` and `instructor-service` sent the login OAuth client credentials together with the Drive refresh token to `POST https://oauth2.googleapis.com/token`, which Google rejected with `401 Unauthorized` (`"error": "unauthorized_client"`).
2. **Secondary Frontend / Gateway Issues Discovered During Testing**:
   - `axiosInstance.js` did not guard 401 token-refresh retries with `config._retry`, causing repeated retries on persistent 401s until hitting API Gateway's `429 RATE_LIMIT_EXCEEDED`.
   - `CreateCourse.jsx` used `navigate('/instructor/edit-course/' + id)` on initial autosave, which unmounted the active `CourseMediaUploader` while an upload was in flight.
   - Google Drive `https://drive.google.com/uc?id=...` URLs were hidden by `onError` in `<img>` tags; converting `uc?id=` to `https://drive.google.com/thumbnail?id=...&sz=w1200` for display allows reliable thumbnail previews while preserving the canonical backend URL.

---

## 2. Fix Implemented
- **Backend Credential Resolution & Hardening**:
  - Updated `course-service/src/main/resources/application.properties` and `instructor-service/src/main/resources/application.properties` to expose `google.drive.client-id=${GOOGLE_DRIVE_CLIENT_ID:}` and `google.drive.client-secret=${GOOGLE_DRIVE_CLIENT_SECRET:}` while retaining non-secret `dummy-*` fallbacks for `google.client-id` / `google.client-secret`.
  - Updated `GoogleDriveProperties.java` in both `course-service` and `instructor-service` to prefer non-blank `google.drive.client-id` / `google.drive.client-secret`, fall back to `google.client-id` / `google.client-secret`, and trim all credential values in `@PostConstruct`.
  - Updated `GoogleDriveService.java` in `course-service` to catch `TokenResponseException` and `HttpResponseException`, log only safe status/error codes (never secrets or tokens), and throw clean actionable messages.
  - Added unit tests in `GoogleDrivePropertiesTest.java`.
- **Docker Container Recreation**:
  - Built `bootJar` for `course-service` and `instructor-service`, rebuilt and recreated `cyberlearnix-course-service` and `cyberlearnix-instructor-service`, and restarted `cyberlearnix-apigateway` to refresh Docker DNS.
- **Frontend Upload UX & Reliability**:
  - Updated `CourseMediaUploader.jsx` to map OAuth/401 failures to `"Your media storage connection needs to be renewed. Please contact the administrator."` and general upload failures to `"We couldn't upload this file. Your course information has been preserved. Please try again."`, prevent concurrent duplicate uploads, and render Google Drive thumbnails reliably.
  - Updated `CourseBuilderModals.jsx` (`UploadFailureDialog`) to disable Retry while uploading and prevent duplicate retry clicks.
  - Updated `axiosInstance.js` to set `config._retry = true` before retrying after token refresh.
  - Updated `CreateCourse.jsx` to use `window.history.replaceState` on initial draft creation so in-flight uploads are never unmounted by autosave.

---

## 3. Files Changed
### Modified
- `course-service/src/main/resources/application.properties`
- `course-service/src/main/java/com/lms/courseservice/config/GoogleDriveProperties.java`
- `course-service/src/main/java/com/lms/courseservice/service/GoogleDriveService.java`
- `instructor-service/src/main/resources/application.properties`
- `instructor-service/src/main/java/com/example/instructorservice/config/GoogleDriveProperties.java`
- `FD_LMS/UI/src/api/axiosInstance.js`
- `FD_LMS/UI/src/components/instructor/course-builder/CourseMediaUploader.jsx`
- `FD_LMS/UI/src/components/instructor/course-builder/CourseBuilderModals.jsx`
- `FD_LMS/UI/src/components/instructor/course-builder/CoursePreview.jsx`
- `FD_LMS/UI/src/pages/instructor/CreateCourse.jsx`

### Created
- `course-service/src/test/java/com/lms/courseservice/config/GoogleDrivePropertiesTest.java`
- `COURSE_CREATION_EVIDENCE/10_gdrive_thumbnail_uploaded.png`
- `CHATGPT_REVIEW.md`

---

## 4. Actual Tests and Results
| Test | Command / Scope | Result |
| :--- | :--- | :--- |
| Backend Compile & Unit Tests | `.\gradlew.bat :course-service:test --tests "com.lms.courseservice.config.GoogleDrivePropertiesTest" :instructor-service:compileJava` | **PASS** (3/3 unit tests passed, `BUILD SUCCESSFUL`) |
| Docker Rebuild & Health | `docker compose -p lms -f docker-compose.yaml --env-file docker/.env up -d --build --no-deps course-service instructor-service` + `docker restart cyberlearnix-apigateway` | **PASS** (`cyberlearnix-course-service` and `cyberlearnix-instructor-service` both `healthy`, logged `dedicatedDriveClient=true`) |
| Live API Google Drive Upload | `POST http://localhost:8080/api/v1/upload/video` with PNG `FormData` | **PASS** (`200 OK`, returned `https://drive.google.com/uc?id=1tUTZmQfH5fVSlPvXj-3HTJrn1G9wxywJ`) |
| Frontend Production Build | `npm.cmd run build` (`vite build`) in `FD_LMS/UI` | **PASS** (2649 modules, built in 8.30s, 0 errors) |
| Playwright E2E Thumbnail Upload & Preview | `verify_gdrive_upload.mjs` on `http://localhost:5173/instructor/create-course` | **PASS** (`200 OK` upload, `courseId=367` saved, thumbnail rendered in Course Preview) |
| PostgreSQL Persistence | `docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db` | **PASS** (`courses.id=367` persisted with Google Drive URL) |

---

## 5. Google Drive Upload Evidence
- Direct API upload returned `200 OK`:
  - File ID: `1tUTZmQfH5fVSlPvXj-3HTJrn1G9wxywJ`, size: `70` bytes, URL: `https://drive.google.com/uc?id=1tUTZmQfH5fVSlPvXj-3HTJrn1G9wxywJ`
- Playwright browser upload returned `200 OK`:
  - File ID: `1sr6WE_eQgqdpNt3FTMfSqcwQn1FNSbhy`, size: `70` bytes, URL: `https://drive.google.com/uc?id=1sr6WE_eQgqdpNt3FTMfSqcwQn1FNSbhy`
- Screenshot captured: `COURSE_CREATION_EVIDENCE/10_gdrive_thumbnail_uploaded.png`

---

## 6. Database Persistence Evidence
Verified in `cyberlearnix-postgres` (`lms_course_db`):
- `SELECT id, title, thumbnail, status FROM courses WHERE id = 367;`
  - `id`: `367`
  - `title`: `GDrive Upload Test 1796743219880`
  - `thumbnail`: `https://drive.google.com/uc?id=1sr6WE_eQgqdpNt3FTMfSqcwQn1FNSbhy`
  - `status`: `DRAFT`

---

## 7. Remaining Issues
- None for Google Drive OAuth token exchange or course thumbnail/media upload through `course-service`.

---

## 8. Verdict
**PASS** — Google Drive OAuth2 `401 unauthorized_client` resolved, containers rebuilt and verified healthy, live Google Drive file uploads confirmed (`200 OK`), PostgreSQL persistence verified, and Playwright E2E + frontend production build passed.
