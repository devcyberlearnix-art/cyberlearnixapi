# 05 — Multipart File Upload Forensic Audit

**Total Multipart / File Upload Endpoints:** 21  
**Content-Type:** `multipart/form-data`  

---

## 1. Architecture of File Uploads

Asivo LMS handles file uploads across three key domains:
1. **User Profile & Cover Photos:** Handled in `user-service` via `GoogleDriveService` or fallback local disk storage in `uploads/`.
2. **Hero Banners:** Handled in `course-service` for landing page banner imagery with dynamic appearance settings.
3. **Course Materials & Module Resources:** Handled in `course-service` and `instructor-service` for PDF documents, syllabi, lecture previews, and video media.

---

## 2. Multipart Endpoints Inventory

| # | Service | Method | Route | Controller & Method | Form Parts / Fields | Storage Destination | Max Permitted Size |
|---|---|---|---|---|---|---|---|
| 1 | **admin-service** | `POST` | `/api/v1/admin/banners/upload-image` | `AdminBannerController.uploadBannerImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 2 | **admin-service** | `POST` | `/api/v1/admin/banners/validate-image` | `AdminBannerController.validateBannerImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 3 | **admin-service** | `GET` | `/api/v1/admin/profile/photo` | `AdminController.uploadProfilePhoto` | `photo` (MultipartFile), `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 4 | **admin-service** | `GET` | `/api/v1/admin/profile/cover-photo` | `AdminController.uploadCoverPhoto` | `coverPhoto` (MultipartFile), `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 5 | **admin-service** | `POST` | `/api/v1/admin/media/upload` | `CmsAuxiliaryAdminController.uploadMedia` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 6 | **admin-service** | `POST` | `/api/v1/admin/landing-page/hero/image` | `CmsHeroAdminController.uploadHeroImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 7 | **course-service** | `POST` | `/api/v1/admin/banners/upload-image` | `BannerController.uploadBannerImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 8 | **course-service** | `POST` | `/api/v1/admin/banners/validate-image` | `BannerController.validateBannerImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 9 | **course-service** | `POST` | `/api/v1/upload/video` | `CloudinaryController.uploadVideo` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 10 | **course-service** | `POST` | `/api/v1/upload/admin/banners/upload-image` | `CloudinaryController.uploadBannerImage` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 11 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/upload` | `ModuleController.uploadResource` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 12 | **user-service** | `POST` | `/api/v1/instructors/applications/documents/{docType}` | `InstructorController.uploadDocument` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 13 | **user-service** | `POST` | `/api/v1/instructors/applications` | `InstructorController.applyForInstructor` | `applicationBody` (InstructorApplyRequest), `resume` (MultipartFile), `educationalCertificates` (MultipartFile), `governmentIdProof` (MultipartFile), `experienceLetter` (MultipartFile), `internshipCertificate` (MultipartFile), `skillCertificates` (MultipartFile), `portfolio` (MultipartFile), `demoLecturePpt` (MultipartFile), `demoLectureRecording` (MultipartFile), `projects` (MultipartFile), `passportPhoto` (MultipartFile), `bankDetails` (MultipartFile), `panDocument` (MultipartFile), `applicationForm` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 14 | **user-service** | `GET` | `/api/v1/instructors/profile/photo` | `InstructorProfileController.uploadInstructorPhoto` | `file` (MultipartFile), `photo` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 15 | **user-service** | `GET` | `/api/v1/instructors/profile/cover-photo` | `InstructorProfileController.uploadInstructorCoverPhoto` | `file` (MultipartFile), `coverPhoto` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 16 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerJson` | `profilePhotoFile` (MultipartFile), `fileParam` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 17 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerMultipart` | `profilePhotoFile` (MultipartFile), `fileParam` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 18 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerFormUrlEncoded` | `profilePhotoFile` (MultipartFile), `fileParam` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 19 | **user-service** | `GET` | `/api/v1/users/me/photo` | `UserController.uploadProfilePhoto` | `file` (MultipartFile), `photo` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 20 | **user-service** | `GET` | `/api/v1/users/me/cover-photo` | `UserController.uploadCoverPhoto` | `file` (MultipartFile), `coverPhoto` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |
| 21 | **user-service** | `POST` | `/api/v1/users/public/upload-photo` | `UserController.uploadPhotoPublic` | `file` (MultipartFile) | Google Drive / Local Storage | 10MB (Images), 100MB (Videos) |


---

## 3. Spring Boot File Upload Configuration Guidelines

In all microservices handling uploads:
```yaml
spring:
  servlet:
    multipart:
      enabled: true
      max-file-size: 100MB
      max-request-size: 120MB
```

In Insomnia:
- Requests must use **Multipart Form** body type (`mimeType: "multipart/form-data"`).
- File parts must use type `file` with the appropriate part name (`file`, `profilePhoto`, `coverPhoto`, `image`).
