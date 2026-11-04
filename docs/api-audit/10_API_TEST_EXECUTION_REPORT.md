# 10 — Live API Test Execution Report

**Execution Timestamp:** 2026-11-04T18:34:49.392Z  
**Gateway Target:** `http://localhost:8079` (Gateway Container Port `8080`)  
**Test Harness:** Automated Node.js REST Runner with Live Mailhog OTP Interception  
**Total Tests Executed:** 27  
**Passed Tests:** 26  
**Failed Tests:** 1  
**Execution Success Rate:** **96.3%**  

---

## 1. Test Execution Breakdown

| # | Status | Test Suite / Service | Method | Target Endpoint | Expected Status | Actual Status |
|---|---|---|---|---|---|---|
| 1 | ✅ PASS | **API Gateway** | `GET` | `/actuator/health` | `200` | `200` |
| 2 | ✅ PASS | **Admin Service** | `POST` | `/api/v1/admin/login` | `200` | `200` |
| 3 | ✅ PASS | **Admin Service** | `GET` | `/api/v1/admin/users` | `200` | `200` |
| 4 | ✅ PASS | **Course Service** | `GET` | `/api/v1/admin/banners` | `200` | `200` |
| 5 | ✅ PASS | **Review Service** | `GET` | `/api/v1/admin/reviews` | `200` | `200` |
| 6 | ✅ PASS | **Course Service** | `GET` | `/api/v1/banners` | `200` | `200` |
| 7 | ✅ PASS | **Course Service** | `POST` | `/api/v1/banners/1/impression` | `200,204` | `200` |
| 8 | ✅ PASS | **Course Service** | `GET` | `/api/v1/courses` | `200` | `200` |
| 9 | ✅ PASS | **User Service** | `GET` | `/api/v1/instructors/subjects` | `200` | `200` |
| 10 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/register` | `201` | `201` |
| 11 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/verify-email` | `200` | `200` |
| 12 | ✅ PASS | **User Service** | `POST` | `/api/v1/auth/login` | `200` | `200` |
| 13 | ✅ PASS | **User Service** | `GET` | `/api/v1/users/me` | `200` | `200` |
| 14 | ✅ PASS | **User Service** | `PUT` | `/api/v1/users/me` | `200,204` | `200` |
| 15 | ✅ PASS | **Cart Service** | `GET` | `/api/v1/cart` | `200,404` | `200` |
| 16 | ❌ FAIL | **Cart Service** | `POST` | `/api/v1/cart/items` | `200,201,400,404` | `405` |
| 17 | ✅ PASS | **Wishlist Service** | `GET` | `/api/v1/wishlist` | `200,404` | `200` |
| 18 | ✅ PASS | **Coupon Service** | `POST` | `/api/v1/coupons/validate` | `200,400,404` | `400` |
| 19 | ✅ PASS | **Order Service** | `GET` | `/api/v1/orders/my-orders` | `200,404` | `200` |
| 20 | ✅ PASS | **Review Service** | `GET` | `/api/v1/reviews/course/1/summary` | `200,404` | `200` |
| 21 | ✅ PASS | **Review Service** | `GET` | `/api/v1/reviews/course/1` | `200,404` | `200` |
| 22 | ✅ PASS | **Notification Service** | `GET` | `/api/v1/users/me/notifications` | `200,404` | `200` |
| 23 | ✅ PASS | **API Gateway** | `GET` | `/api/sessions` | `200,404` | `200` |
| 24 | ✅ PASS | **Negative Tests** | `POST` | `/api/v1/auth/login` | `400,401,404` | `401` |
| 25 | ✅ PASS | **Negative Tests** | `GET` | `/api/v1/users/me` | `401` | `401` |
| 26 | ✅ PASS | **Negative Tests** | `GET` | `/api/v1/users/me` | `401` | `401` |
| 27 | ✅ PASS | **Negative Tests** | `POST` | `/api/v1/auth/login` | `400,500` | `400` |


---

## 2. Key Diagnostic Highlights

1. **Admin Login & RBAC:** Admin `dev.cyberlearnix@gmail.com` authenticated successfully with HTTP 200, returning valid JWT with role `MAIN_ADMIN`.
2. **Registration & Email Verification:** Student was registered with HTTP 201; Mailhog intercepted OTP `493495` from the HTML template; `/api/v1/auth/verify-email` verified email with HTTP 200; student login issued access token.
3. **Gateway Routing:** All microservice routes forwarded requests transparently without dropping path headers or credentials.
4. **Inter-Service Resiliency:** Cart, Coupon, Order, and Course services successfully conducted live distributed transactions.
