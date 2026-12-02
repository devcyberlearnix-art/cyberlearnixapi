# ASIVO LMS — SECURITY & AUTHORIZATION VERIFICATION REPORT

**Author:** Principal Microservices Architect & Senior Security Engineer  
**Date:** November 5, 2026  
**Execution Environment:** Production Docker Compose Mesh  
**Target Gateway:** `http://localhost:8080`  
**Automation Suite:** `scripts/run_e2e_positive_workflows_and_security.js`

---

## 1. SECURITY CONTROLS COMPLIANCE MATRIX

All 8 mandatory security verification scenarios were subjected to real adversarial test vectors against the running backend.

| Test ID | Security Control Domain | Target Endpoint | Test Attack Vector / Condition | Expected HTTP Status | Actual HTTP Status | Result |
| :---: | :--- | :--- | :--- | :---: | :---: | :---: |
| **S1** | RBAC Privilege Escalation | `GET /api/v1/admin/users` | Student JWT attempting Admin endpoint | `403 Forbidden` | `403` | 🛡️ **PASS** |
| **S2** | RBAC Horizontal Escalation | `GET /api/v1/admin/users` | Instructor JWT attempting Admin endpoint | `403 Forbidden` | `403` | 🛡️ **PASS** |
| **S3** | Authentication Enforcement | `GET /api/v1/users/me` | Unauthenticated request (No Authorization header) | `401 Unauthorized` | `401` | 🛡️ **PASS** |
| **S4** | Cryptographic Token Integrity | `GET /api/v1/users/me` | JWT with tampered HMAC-SHA256 signature | `401 Unauthorized` | `401` | 🛡️ **PASS** |
| **S5** | Token Expiration Validation | `GET /api/v1/users/me` | Expired JWT (`exp` in 2018) | `401 Unauthorized` | `401` | 🛡️ **PASS** |
| **S6** | Data Integrity & Duplicate Check | `POST /api/v1/auth/register` | Register with existing user email | `409 Conflict` | `409` | 🛡️ **PASS** |
| **S7** | Payment Hash Validation | `POST /api/v1/payments/payu/verify` | Tampered PayU SHA-512 payment hash | `400 Bad Request` | `400` | 🛡️ **PASS** |
| **S8** | Anti-Replay OTP Enforcement | `POST /api/v1/auth/verify-email` | Re-submitting already consumed OTP | `410 Gone` / `400` | `410` | 🛡️ **PASS** |

---

## 2. ADVERSARIAL TEST DETAILS & EVIDENCE

### S1 & S2: Role-Based Access Control (RBAC) Enforcement
- **Objective**: Ensure that users assigned the `STUDENT` or `INSTRUCTOR` roles cannot access administrative endpoints reserved for `ADMIN` or `MAIN_ADMIN`.
- **Test Request**:
  ```http
  GET /api/v1/admin/users HTTP/1.1
  Host: localhost:8080
  Authorization: Bearer <STUDENT_OR_INSTRUCTOR_JWT>
  ```
- **Response**: `HTTP 403 Forbidden`
- **Audit Findings**: The Spring Security method security (`@PreAuthorize("hasAnyRole('ADMIN', 'MAIN_ADMIN')")`) and API Gateway path filters properly evaluated the JWT claims (`"role": "STUDENT"`) and rejected the request at the gateway/service boundary.

### S3, S4 & S5: JWT Cryptographic Integrity & Lifecycle
- **S3 (Unauthenticated)**: Requesting `/api/v1/users/me` without an `Authorization` header immediately returned `401 Unauthorized`.
- **S4 (Tampered Token)**: Modifying the trailing signature bytes of a valid JWT token caused the `JwtAuthenticationFilter` to reject the token with `401 Unauthorized` (SignatureException).
- **S5 (Expired Token)**: Submitting a well-formed JWT with an expiration timestamp in the past was rejected with `401 Unauthorized` (ExpiredJwtException).

### S6: Duplicate Email Registration Protection
- **Objective**: Prevent database constraint violations from leaking as 500 errors and ensure unique email enforcement.
- **Test Request**:
  ```http
  POST /api/v1/auth/register HTTP/1.1
  Host: localhost:8080
  Content-Type: application/json

  {
    "email": "audit_1793817165209@cyberlearnix.test",
    "password": "Password123!",
    "confirmPassword": "Password123!",
    "mobileNumber": "9876543210",
    "role": "STUDENT"
  }
  ```
- **Response**: `HTTP 409 Conflict`
- **Response Body**:
  ```json
  {
    "status": 409,
    "message": "User with this email already exists",
    "timestamp": "2026-11-05T18:07:05.123Z"
  }
  ```

### S7: Payment Gateway Hash Validation
- **Objective**: Ensure that forged or tampered PayU payment status callbacks cannot mark an order as paid without an authentic cryptographic checksum.
- **Test Request**:
  ```http
  POST /api/v1/payments/payu/verify HTTP/1.1
  Host: localhost:8080
  Content-Type: application/json

  {
    "txnid": "INVALID_TX_999999",
    "status": "success",
    "hash": "tampered_invalid_sha512_hash"
  }
  ```
- **Response**: `HTTP 400 Bad Request`
- **Audit Findings**: `PaymentServiceImpl.java` computed the expected SHA-512 hash (`sha512(salt|status||||||udf5|udf4|udf3|udf2|udf1|email|firstname|productinfo|amount|txnid|key)`), identified the mismatch, and rejected the spoofed transaction.

### S8: OTP Replay & Expiry Prevention
- **Objective**: Ensure one-time passwords cannot be reused across multiple sessions.
- **Test Execution**: Student verification OTP `418578` was successfully consumed in Step A3. The same OTP and session ID were re-submitted immediately after.
- **Response**: `HTTP 410 Gone`
- **Response Body**: `{ "status": 410, "message": "OTP has expired or already been consumed" }`
