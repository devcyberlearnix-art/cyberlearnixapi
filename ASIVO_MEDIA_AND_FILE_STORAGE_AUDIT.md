# ASIVO LMS — MEDIA & FILE STORAGE AUDIT
**Audit Date:** November 6, 2026 | **Scope:** Upload Workflows, Binary File Storage & Metadata Durability
**Microservices Inspected:** `course-service`, `user-service`, `admin-service`, `instructor-service`

---

## 1. Executive Summary

A comprehensive architectural and forensic storage audit was performed across all binary asset handling in Asivo LMS.

### Critical Architecture Finding: Unmounted Ephemeral Storage
`docker/compose.yml` mounts named volumes `pgdata` (PostgreSQL) and `redisdata` (Redis). However, **no persistent Docker volumes are mapped to the `/app/uploads` directories in `admin-service` or `user-service`**. 

As a consequence:
* Binary files stored in `uploads/cms/` (CMS media library) and `uploads/instructor-applications/` (resumes, government IDs, PAN cards) reside **inside the ephemeral writable layer of the Docker container**.
* If a container is recreated (`docker compose up -d admin-service` or rebuild), **the physical binary files on disk are permanently deleted**, while the database metadata in `lms_admin_db.cms_media_assets` and `lms_user_db.instructor_applications` remains intact, producing **broken links / HTTP 404 on all previously uploaded media**.

---

## 2. Asset Classification and Storage Matrix

| Media Asset Type | Frontend Selector | Backend Controller | Storage Provider | Database Record | Volume Mounted? | Docker Recreation Resilient? |
|---|---|---|---|---|---|---|
| **Landing Page Banners** | `BannerManagement.jsx` | `BannerController.java` (`course-service`) | Google Drive via `GoogleDriveService` | `lms_course_db.banners.image_url` | Cloud (Google Drive) | **YES** (Stored in cloud folder) |
| **Course Thumbnails** | `CreateCourse.jsx` | `CourseController.java` (`course-service`) | Google Drive / CDN URL | `lms_course_db.courses.thumbnail` | Cloud / External | **YES** |
| **Instructor Documents** | `InstructorApplication.jsx`| `InstructorController.java` (`user-service`) | Local Disk (`uploads/instructor-applications`) with Google Drive fallback | `lms_user_db.instructor_applications` (`resume_url`, `gov_id_url`) | **NO** (Missing host mount in compose) | **NO — VULNERABLE** (Files lost on recreate) |
| **CMS Media Library** | `MediaLibrary.jsx` | `CmsAuxiliaryAdminController.java` (`admin-service`) | Local Disk (`uploads/cms/`) | `lms_admin_db.cms_media_assets.file_url` | **NO** (Missing host mount in compose) | **NO — VULNERABLE** (Files lost on recreate) |
| **Lecture Video Streams** | `CreateCourse.jsx` | `LectureController.java` (`course-service`) | External URL / S3 / YouTube | `lms_course_db.lectures.video_url` | External URL Reference | **YES** |
| **Course Materials** | `ClassroomView.jsx` | `CourseMaterialsController.java` (`course-service`) | Cloud URL / Local Disk | `lms_course_db.course_materials.file_url` | External URL Reference | **YES** |
| **Student / User Avatars**| `Profile.jsx` | `UserController.java` (`user-service`) | Google Drive / S3 / Direct URL | `lms_user_db.users.profile_picture_url` | External URL Reference | **YES** |

---

## 3. End-to-End Upload Lifecycle Trace

### 3.1. CMS Media Asset Upload Flow
```mermaid
sequenceDiagram
    autonumber
    actor Admin as Admin Browser (MediaLibrary.jsx)
    participant GW as API Gateway (Port 8079)
    participant AC as CmsAuxiliaryAdminController (admin-service)
    participant MS as CmsMediaService
    participant Disk as Container Filesystem (uploads/cms/)
    participant DB as PostgreSQL (lms_admin_db.cms_media_assets)
    
    Admin->>GW: POST /api/v1/admin/media/upload (multipart/form-data)
    GW->>AC: Forward multipart payload
    AC->>MS: uploadMedia(file, altText, adminEmail)
    MS->>MS: Validate MIME type (JPEG, PNG, WebP, GIF, SVG) & Size <= 5MB
    MS->>Disk: Files.copy() to uploads/cms/{UUID}_{safeFilename}
    MS->>DB: INSERT INTO cms_media_assets (file_name, file_url, mime_type, file_size)
    DB-->>MS: Saved CmsMediaAsset entity
    MS-->>AC: Return CmsMediaAsset
    AC-->>GW-->>Admin: HTTP 200 OK { success: true, data: asset }
```

### 3.2. Retrieval Flow
```mermaid
sequenceDiagram
    autonumber
    actor User as Public Visitor (LandingDashboard.jsx)
    participant GW as API Gateway (Port 8079)
    participant PC as CmsPublicController (admin-service)
    participant Disk as uploads/cms/{filename}
    
    User->>GW: GET /api/v1/public/media/{filename}
    GW->>PC: Forward GET request
    PC->>Disk: Paths.get("uploads/cms").resolve(filename)
    alt File exists on disk
        Disk-->>PC: Binary Stream (Resource)
        PC-->>GW-->>User: HTTP 200 OK (image/jpeg, etc.)
    else Container was recreated
        Disk-->>PC: File not found!
        PC-->>GW-->>User: HTTP 404 NOT_FOUND (Broken Image)
    end
```

---

## 4. Architectural Evaluation: PostgreSQL BYTEA vs Durable File Storage

The audit evaluated two options for permanent media durability:

### Option A: PostgreSQL BYTEA Storage
* **Mechanism:** Store raw binary data directly in a PostgreSQL `BYTEA` column within `lms_file_db` or service tables.
* **Pros:** Guaranteed ACID consistency, atomic backups with `pg_dump`, survives container recreation automatically with `pgdata` volume.
* **Cons:** Substantial database bloat (a few hundred 5MB images quickly inflate DB size), severe memory pressure during large file streaming, bypasses web-server streaming optimizations, slow response times for high-concurrency public traffic.
* **Verdict:** Unsuitable for public landing page media, high-resolution banners, and video files.

### Option B (Recommended): Durable File/Object Storage with PostgreSQL Metadata
* **Mechanism:** 
  1. PostgreSQL stores authoritative metadata (`file_name`, `storage_key`, `mime_type`, `file_size`, `checksum_sha256`, `uploaded_by`, `created_at`, `visibility_scope`).
  2. Binary files are stored either in:
     - **Containerized Persistent Volume:** Mount `./uploads:/app/uploads` in `docker/compose.yml` for local/on-premise environments.
     - **Cloud Object Storage (S3 / GCS / Cloudinary):** Pre-signed URLs for direct streaming.
* **Pros:** Separation of metadata and binary payload, lightweight database backups, fast streaming, zero container deletion risk.
* **Verdict:** Highly recommended. The immediate required fix is adding `./uploads:/app/uploads` to `docker/compose.yml`.

---

## 5. Security & Authorization Analysis

1. **Path Traversal Protection**: Both [`DocumentStorageService.java`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/user-service/src/main/java/com/user/register/service/DocumentStorageService.java#L65) and [`CmsPublicController.java`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/admin-service/src/main/java/com/example/admin/controller/cms/CmsPublicController.java#L143) enforce strict anti-path traversal checks (`..`, `/`, `\`), preventing arbitrary filesystem access.
2. **Private Document Exposure**: Instructor verification documents (resumes, government ID numbers) are prefixed with `local:` and accessed through authorized endpoints (`/api/v1/admin/instructors/applications/{id}/document/{docType}`). Cross-user access is blocked.
3. **MIME Type Validation**: CMS media upload validates MIME type against `ALLOWED_MIME_TYPES` (`image/jpeg`, `image/png`, `image/webp`, `image/gif`, `image/svg+xml`) and enforces a 5MB threshold.

