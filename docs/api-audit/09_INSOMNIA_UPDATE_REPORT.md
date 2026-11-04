# 09 — Insomnia Collection & Workspace Audit Report

**Workspace Name:** `lms`  
**Target Environment:** `Base Environment`  
**Collection Export Format:** Standard Insomnia Collection Schema Version 4  
**Export Files:**  
- Root directory: `lms-insomnia-collection.json` (980 KB)  
- Audit directory: `docs/api-audit/lms-insomnia-collection.json` (980 KB)  

---

## 1. Executive Summary of Changes

1. **Existing Collection Preservation:** Retained the existing workspace and collection NeDB records without creating disconnected duplicate workspaces.
2. **Standardized Naming:** Renamed root workspace and collection project from `CyberLearnix LMS - Complete API Collection` to `lms`.
3. **Environment Standardization:** Configured the base environment with exact required variables:
   - `baseUrl`: `http://localhost:8080`
   - `gatewayPort`: `8080`
   - `environment`: `local`
   - `accessToken`: dynamic bearer token
   - `refreshToken`: dynamic refresh token
4. **URL Standardization:** Updated all 299 pre-existing requests to use `{{ _.baseUrl }}/api/...` and eliminated hardcoded ports or direct microservice ports.
5. **Full Endpoint Coverage:** Added **450 newly audited requests** covering every discovered controller endpoint, bringing the total collection requests to **749 requests**.
6. **Folder Restructuring:** Organized requests into the required 15 numbered top-level folders.

---

## 2. Numbered Folder Architecture

| Folder ID / Number | Folder Name | Requests Contained | Scope & Microservice |
|---|---|---|---|
| `00` | `00 - Environment & Authentication` | 18 | Base Auth, Token Refresh, Password Reset |
| `01` | `01 - API Gateway` | 8 | Actuator Health, Session Management, Routing |
| `02` | `02 - User Service` | 69 | User Lifecycle, Unified Profile, OTP Verification |
| `03` | `03 - Admin Service` | 126 | Admin Governance, User Audit, Telemetry |
| `04` | `04 - Course Service` | 144 | Courses, Curriculum, Banners, Certificates |
| `05` | `05 - Instructor Service` | 19 | Instructor Dashboard, Modules, Grading |
| `06` | `06 - Cart Service` | 11 | Cart CRUD, Coupon Apply, Checkout |
| `07` | `07 - Coupon Service` | 15 | Coupon Validation, Management, Campaigns |
| `08` | `08 - Order Service` | 9 | Order Placement, Order Query, History |
| `09` | `09 - Payment Service` | 25 | PayU Creation, Verify, Checkout, Refunds |
| `10` | `10 - Review Service` | 12 | Student Reviews, Course Ratings, Moderation |
| `11` | `11 - Wishlist Service` | 7 | Wishlist Toggle, Move to Cart |
| `12` | `12 - Notification Service` | 41 | Notifications, Broadcast, Device Tokens |
| `13` | `13 - End-to-End Business Flows` | 12 | Full E2E checkout and approval chains |
| `99` | `99 - Negative & Validation Tests` | 12 | Negative auth, malformed JSON, 401/403 tests |
