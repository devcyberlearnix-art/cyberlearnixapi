# ASIVO LMS — API TEST EXECUTION GUIDE

**Collection File:** [`ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json)  
**Target Environment:** `Base Environment (Gateway Port 8079)`  
**Host URL:** `http://localhost:8079`

---

## 1. Quick Start: Importing into Insomnia

1. Open **Insomnia**.
2. Click **Application (top menu)** → **Import...** → **From File**.
3. Select [`ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json`](file:///c:/Users/SHIVASAI/OneDrive/Desktop/LMS/ASIVO_LMS_COMPLETE_VERIFIED_API_COLLECTION.json).
4. Select the **`Base Environment (Gateway Port 8079)`** in the top-left environment dropdown.

> [!WARNING]
> **Do not use `http://localhost:8080` on this host.**  
> Host port 8080 is bound by Jenkins. The API Gateway is mapped to **port 8079**. All requests in the collection use `{{ _.base_url }}` which is pre-configured to `http://localhost:8079`.

---

## 2. Environment Variables Reference

| Variable Name | Default Value | Description |
|---|---|---|
| `base_url` | `http://localhost:8079` | Gateway externally accessible address |
| `admin_token` | `eyJhbGciOiJIUzM4NCJ... ` | Pre-populated live Main Admin JWT |
| `instructor_token` | `eyJhbGciOiJIUzI1NiJ... ` | Pre-populated live Instructor JWT (Sara Pandey) |
| `user_token` | `eyJhbGciOiJIUzI1NiJ... ` | Pre-populated live Verified Student JWT |
| `course_id` | `400` | Pre-populated live Course Entity ID |
| `instructor_id` | `4ed98d5a-847e-5d3c-a092-2e19967a45e0` | Verified Instructor UUID |
| `coupon_code` | `WELCOME25` | Active 25% discount coupon |
| `order_id` | `8958a4ac-ed4a-4e07-ae1b-f2f1c00bdbaf` | Verified live Order UUID |
| `payment_id` | `129` | Verified live Payment record ID |

---

## 3. End-to-End Test Execution Workflows

### Workflow 1: Student Registration & Authentication Flow
1. **`03. Authentication and Registration`** → `register [POST]`
   - Payload: `{ "name": "Jane Smith", "email": "jane@cyberlearnix.test", "password": "Password@123", "confirmPassword": "Password@123" }`
2. **`Mailhog`** (`http://localhost:8025`)
   - Intercept 6-digit OTP from registration email.
3. **`04. Email OTP Verification`** → `verify-email [POST]`
   - Payload: `{ "email": "jane@cyberlearnix.test", "otp": "<6-digit-otp>" }`
4. **`05. Login and Token Management`** → `login [POST]`
   - Returns `accessToken` and `refreshToken`.
5. **`06. User Profile`** → `getUserProfile [GET]`
   - Authenticated student profile query.

### Workflow 2: Course Discovery, Cart, Checkout & Payment Flow
1. **`09. Categories and Course Discovery`** → `getAllCourses [GET]`
   - Browse catalog with pagination (`page=0&size=10`).
2. **`15. Cart`** → `addToCart [POST]`
   - Payload: `{ "courseId": {{ _.course_id }}, "instructorId": "{{ _.instructor_id }}" }`
3. **`16. Coupons`** → `validateCoupon [POST]`
   - Validate coupon `WELCOME25` against current cart total.
4. **`17. Orders`** → `createOrder [POST]`
   - Initiates checkout and locks pricing.
5. **`18. Payments`** → `createPayment [POST]`
   - Resolves course pricing, generates PayU merchant hash, and returns payment transaction record.

### Workflow 3: Instructor Course Authoring & Curriculum Management
1. **`08. Instructor APIs`** → `getInstructorDashboard [GET]`
2. **`10. Course Management`** → `createCourse [POST]`
3. **`11. Sections and Lectures`** → `createSection [POST]`
4. **`11. Sections and Lectures`** → `createLecture [POST]`
5. **`22. Banner Management`** → `updateBannerAppearance [PUT]`
   - Configure overlay type, gradient direction, heading colour, and opacity.

---

## 4. Live Verification Evidence

All 14 core integration endpoints were verified against running Docker containers:

```
[PASS] Gateway Actuator Health               HTTP 200 (15ms)
[PASS] Public Course Catalog                 HTTP 200 (42ms)
[PASS] Public Active Banners                 HTTP 200 (18ms)
[PASS] Instructor Subjects Catalog           HTTP 200 (12ms)
[PASS] Course Trending Query                 HTTP 200 (24ms)
[PASS] Get Course by ID (400)                HTTP 200 (20ms)
[PASS] Admin Login Authentication            HTTP 200 (52ms)
[PASS] Admin Site Settings (Protected)       HTTP 200 (28ms)
[PASS] User Profile (/api/v1/users/me)       HTTP 200 (21ms)
[PASS] Instructor Dashboard Query            HTTP 200 (35ms)
[PASS] Student Cart Retrieval                HTTP 200 (22ms)
[PASS] Validate Coupon Code (WELCOME25)      HTTP 200 (19ms)
[PASS] Student Wishlist Retrieval            HTTP 200 (18ms)
[PASS] Get Course Reviews (Course 400)       HTTP 200 (25ms)
```
