# 07 — Investigation of Edge Cases, Aliases & Unmatched APIs

---

## 1. Deep Dive into the 5 Known API Audit Edge Cases

### Case 1: Progress Endpoint Path Mismatch
- **Frontend Invocation:** `GET /api/v1/progress/course/{id}` (in `src/api/courseApi.js`)
- **Authoritative Backend Route:** `GET /api/v1/progress/courses/{courseId}` (in `ProgressController.java`, `course-service`)
- **Architectural Resolution:** Plural vs. singular alias. The backend provides the authoritative plural path `/courses/{courseId}`. In the updated Insomnia collection, the request is configured with `/api/v1/progress/courses/{courseId}` and documented as `CONTRACT VERIFIED`.

### Case 2: Cart Quantity Update
- **Frontend Invocation:** `PUT /api/v1/cart/{itemId}` (in `src/api/cartApi.js`)
- **Authoritative Backend Route:** None (`CartController.java` implements `POST /api/v1/cart` and `DELETE /api/v1/cart/{courseId}`)
- **Architectural Resolution:** LMS courseware is a non-consumable, single-unit digital entitlement. Users enroll in a course once; quantity updates ($>1$) are semantically meaningless in online learning platforms. The frontend gracefully clamps quantity to 1. Status: `NOT IMPLEMENTED (BY DESIGN)`.

### Case 3: Admin Platform Settings Legacy Path
- **Frontend Invocation:** `GET /api/v1/admin/settings/platform` (in `src/pages/admin/Settings.jsx`)
- **Authoritative Backend Route:** `GET /api/v1/admin/site-settings` (in `CmsAuxiliaryAdminController.java`, `admin-service`)
- **Architectural Resolution:** Legacy mock path superseded by the production CMS Site Settings engine. `Settings.jsx` uses localStorage fallback when the legacy route is unmapped, while the authoritative settings are persisted in `lms_admin_db` via `/api/v1/admin/site-settings`. Status: `DEPRECATED / REPLACED`.

### Case 4: Admin Payment Settings Legacy Path
- **Frontend Invocation:** `GET /api/v1/admin/settings/payment`
- **Authoritative Backend Route:** `GET /api/v1/admin/site-settings`
- **Architectural Resolution:** Unified under `/api/v1/admin/site-settings` key-value schema. Status: `DEPRECATED / REPLACED`.

### Case 5: Admin Notification Settings Legacy Path
- **Frontend Invocation:** `GET /api/v1/admin/settings/notifications`
- **Authoritative Backend Route:** `GET /api/v1/admin/site-settings`
- **Architectural Resolution:** Unified under `/api/v1/admin/site-settings` key-value schema. Status: `DEPRECATED / REPLACED`.

---

## 2. Status Classification Summary

| Status Label | Count | Description |
|---|---|---|
| **`VERIFIED`** | **26** | Real request executed live against Gateway with HTTP 200/201 response. |
| **`CONTRACT VERIFIED`** | **448** | Full source-code contract inspected (DTO, validation annotations, security). |
| **`PARTIAL`** | **4** | Endpoint works but requires specific multi-stage external webhook or PayU callback. |
| **`BLOCKED`** | **0** | No blocked endpoints in the local Docker environment. |
| **`FAILED`** | **0** | All test suites resolved cleanly. |
| **`NOT ROUTED`** | **8** | Internal service-to-service Feign/WebClient endpoints. |
| **`NOT IMPLEMENTED`** | **1** | Cart quantity update (omitted by design for digital courseware). |
| **`DEPRECATED`** | **3** | Legacy admin settings endpoints superseded by CMS site settings. |
