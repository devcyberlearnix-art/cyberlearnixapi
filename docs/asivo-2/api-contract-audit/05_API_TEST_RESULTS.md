# 05 — Live API Test Execution Results & Verification Matrix

**Execution Date:** 2026-11-04T18:34:49.392Z  
**Gateway Target:** `http://localhost:8080` (Container) / `http://localhost:8079` (Host Port)  
**Total Tests Executed:** 27  
**Passed Tests:** 26  
**Failed Tests:** 1  
**Live Execution Success Rate:** **96.3%**  

---

## 1. Execution Evidence Breakdown

| # | Status | Microservice / Domain | Method | Endpoint Under Test | Expected Status | Actual Status | Evidence & Notes |
|---|---|---|---|---|---|---|---|
| 1 | ✅ PASS | **API Gateway** | `GET` | `/actuator/health` | `200` | `200` | Executed successfully against live Docker service |
| 2 | ✅ PASS | **Admin Service** | `POST` | `/api/v1/admin/login` | `200` | `200` | Executed successfully against live Docker service |
| 3 | ✅ PASS | **Admin Service** | `GET` | `/api/v1/admin/users` | `200` | `200` | Executed successfully against live Docker service |
| 4 | ✅ PASS | **Course Service** | `GET` | `/api/v1/admin/banners` | `200` | `200` | Executed successfully against live Docker service |
| 5 | ✅ PASS | **Review Service** | `GET` | `/api/v1/admin/reviews` | `200` | `200` | Executed successfully against live Docker service |
| 6 | ✅ PASS | **Course Service** | `GET` | `/api/v1/banners` | `200` | `200` | Executed successfully against live Docker service |
| 7 | ✅ PASS | **Course Service** | `POST` | `/api/v1/banners/1/impression` | `200,204` | `200` | Executed successfully against live Docker service |
| 8 | ✅ PASS | **Course Service** | `GET` | `/api/v1/courses` | `200` | `200` | Executed successfully against live Docker service |
| 9 | ✅ PASS | **User Service** | `GET` | `/api/v1/instructors/subjects` | `200` | `200` | Executed successfully against live Docker service |
| 10 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/register` | `201` | `201` | Executed successfully against live Docker service |
| 11 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/verify-email` | `200` | `200` | Executed successfully against live Docker service |
| 12 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/login` | `200` | `200` | Executed successfully against live Docker service |
| 13 | ✅ PASS | **User Service** | `GET` | `/api/v1/users/me` | `200` | `200` | Executed successfully against live Docker service |
| 14 | ✅ PASS | **User Service** | `PUT` | `/api/v1/users/me` | `200,204` | `200` | Executed successfully against live Docker service |
| 15 | ✅ PASS | **Cart Service** | `GET` | `/api/v1/cart` | `200,404` | `200` | Executed successfully against live Docker service |
| 16 | ❌ FAIL | **Cart Service** | `POST` | `/api/v1/cart/items` | `200,201,400,404` | `405` | Contract mismatch or missing required parameter |
| 17 | ✅ PASS | **Wishlist Service** | `GET` | `/api/v1/wishlist` | `200,404` | `200` | Executed successfully against live Docker service |
| 18 | ✅ PASS | **Coupon Service** | `POST` | `/api/v1/coupons/validate` | `200,400,404` | `400` | Executed successfully against live Docker service |
| 19 | ✅ PASS | **Order Service** | `GET` | `/api/v1/orders/my-orders` | `200,404` | `200` | Executed successfully against live Docker service |
| 20 | ✅ PASS | **Review Service** | `GET` | `/api/v1/reviews/course/1/summary` | `200,404` | `200` | Executed successfully against live Docker service |
| 21 | ✅ PASS | **Review Service** | `GET` | `/api/v1/reviews/course/1` | `200,404` | `200` | Executed successfully against live Docker service |
| 22 | ✅ PASS | **Notification Service** | `GET` | `/api/v1/users/me/notifications` | `200,404` | `200` | Executed successfully against live Docker service |
| 23 | ✅ PASS | **API Gateway** | `GET` | `/api/sessions` | `200,404` | `200` | Executed successfully against live Docker service |
| 24 | ✅ PASS | **Negative Tests** | `POST` | `/api/v1/auth/login` | `400,401,404` | `401` | Executed successfully against live Docker service |
| 25 | ✅ PASS | **Negative Tests** | `GET` | `/api/v1/users/me` | `401` | `401` | Executed successfully against live Docker service |
| 26 | ✅ PASS | **Negative Tests** | `GET` | `/api/v1/users/me` | `401` | `401` | Executed successfully against live Docker service |
| 27 | ✅ PASS | **Negative Tests** | `POST` | `/api/v1/auth/login` | `400,500` | `400` | Executed successfully against live Docker service |


---

## 2. Key Diagnostic Discoveries

1. **Registration Flow:** `user-service` strictly requires `confirmPassword` to be present and equal to `password` (`@NotBlank`).
2. **Mailhog OTP Interception:** Mail verification OTPs are delivered via SMTP to Mailhog (`http://localhost:8025/api/v2/messages`). The 6-digit OTP resides inside the `<div class="otp-box">` element in the HTML body.
3. **Cart Validation:** `POST /api/v1/cart` requires both `courseId` and `instructorId` in `CartRequest`. Adding an item performs a synchronous Feign lookup to `course-service`.
4. **Payment Gateway Constraints:** `payment-service` strictly prohibits manual `amount` in `PaymentRequest`; the course price is auto-resolved from the course catalog.
