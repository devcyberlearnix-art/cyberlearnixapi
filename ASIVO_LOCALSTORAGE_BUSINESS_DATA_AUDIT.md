# ASIVO LMS — COMPLETE LOCALSTORAGE USAGE AUDIT
## Comprehensive Scan and Classification of Client Storage Across Frontend Codebase
**Date:** November 7, 2026 | **Auditor & Architect:** Principal Software Architect & QA Lead  
**Scope:** All JavaScript & JSX files in `FD_LMS/UI/src/`

---

### 1. LocalStorage Classification Overview

An exhaustive regex scan of `localStorage.(getItem|setItem|removeItem|clear)` was executed across the frontend codebase. Every discovered key was analyzed and classified into four distinct categories:

1. **Category A: Legitimate Client State & Tokens (Acceptable):** Short-lived authentication credentials, JWT refresh tokens, theme appearance preferences, and non-authoritative user profile caches.
2. **Category B: Illegitimate Business-Data Storage (Defect / Migration Target):** Business data that should reside exclusively in PostgreSQL databases.
3. **Category C: Cache Without Invalidation (Quality Risk):** Local caches that drift from server state because they lack WebSocket or TTL invalidation.
4. **Category D: Dead Code / Deprecated Stores (Cleanup Target):** Files not imported into production builds that still retain localStorage stores.

---

### 2. Comprehensive Key Inventory & Audit Verdict

| Key Name | Files Encountered | Category | Current Usage / Impact | Remediation Recommendation |
| :--- | :--- | :---: | :--- | :--- |
| `theme` | `ProfileDropdown.jsx` | **A** | User interface preference (dark vs light mode). Standard browser usage. | Retain as client preference. |
| `lms_token` / `access_token` | `axiosInstance.js`, `auth.js` | **A** | JWT Bearer access token for gateway API requests. | Retain; standard client authorization. |
| `refresh_token` | `axiosInstance.js`, `authApi.js` | **A** | Long-lived refresh token used for silent JWT rotation. | Retain; standard authentication practice. |
| `lms_user` | `auth.js`, `roleSwitch.js` | **A** | Cached user object (id, email, role) to prevent layout flicker on reload. | Retain with periodic server revalidation. |
| `lms_acting_role` | `roleSwitch.js` | **A** | UI role switching toggle (e.g., instructor viewing student perspective). | Retain as client view state. |
| `asivo_admin_hero_config` | `HeroEditor.jsx`, `LandingDashboard.jsx` | **B** | **REMEDIATED IN PHASE 1**: Completely removed; bound to PostgreSQL. | **0 remaining occurrences**. |
| `lms_custom_courses` | `admin/Courses.jsx` | **B** | **REMEDIATED IN PHASE 1**: Completely removed; bound to `courseApi`. | **0 remaining occurrences**. |
| `lms_classroom_chat_{id}` | `LiveDiscussionHub.jsx` | **B** | Classroom lecture comments cached locally when reviewApi fails. | **Target Phase 2**: Replace with PostgreSQL discussion schema. |
| `lms_subscription` | `Subscription.jsx` | **B** | Fake subscription plan state generated via `setTimeout`. | **Target Phase 2**: Replace with real order/payment APIs. |
| `lms_cart` | `cartApi.js` | **B** | Guest cart items prior to login. Synchronized to server on login. | Acceptable as unauthenticated guest cart. |
| `lms_notifications` | `ProfileDropdown.jsx` | **C** | Static notification list fallback when notification API is unreachable. | Replace with `notificationApi.getUnreadCount()`. |
| `lms_messages` | `ProfileDropdown.jsx` | **C** | Mock messages list in profile menu. | Connect to backend messaging or remove mock dropdown. |
| `lms_courses` | `utils/store.js` | **D** | Legacy mock courses helper. Not imported by any production page. | Safe to delete `utils/store.js`. |
| `lms_orders` | `services/orderService.js` | **D** | Legacy mock orders helper. Checkout uses real `orderApi.js`. | Safe to delete `services/orderService.js`. |

---

### 3. Verification of Zero Remaining Hero & Course LocalStorage

The verification script confirmed:
- `Select-String -Pattern "asivo_admin_hero_config"` -> **0 matches**.
- `Select-String -Pattern "lms_custom_courses"` -> **0 matches**.
Both critical business domains identified in Phase 1 have been 100% liberated from `localStorage`.
