# ASIVO LMS — PAYMENT LIFECYCLE & CRYPTOGRAPHIC VERIFICATION REPORT

**Transaction Lifecycle, PayU SHA-512 Verification & State Machine Audit**
**Microservices:** Payment Service (`cyberlearnix-payment-service`), Order Service (`cyberlearnix-order-service`), Course Service (`cyberlearnix-course-service`)
**Date:** November 6, 2026

---

## 1. Executive Summary

A complete, live trace of the payment lifecycle was executed across the commerce boundary:
`Cart -> Coupon -> Order Creation -> Payment Initiation -> PayU Cryptographic Callback -> Order Confirmation -> Student Course Enrollment`.

The PayU sandbox configuration and SHA-512 callback verification algorithms were tested against adversarial vectors including signature forgery, tampered amounts, duplicate callback delivery, and post-payment privilege granting.

---

## 2. The Complete Transaction Chain

```mermaid
sequenceDiagram
    autonumber
    actor Student
    participant Gateway as API Gateway (8079)
    participant Cart as Cart Service (8081)
    participant Order as Order Service (8084)
    participant Payment as Payment Service (8085)
    participant PayU as PayU Payment Gateway
    participant Course as Course Service (8083)
    participant DB as PostgreSQL

    Student->>Gateway: POST /api/v1/cart (Course 15, Price: 4299.0)
    Gateway->>Cart: Add to Cart
    Student->>Gateway: PUT /api/v1/cart/coupon (WELCOME25)
    Gateway->>Cart: Apply 25% discount
    Student->>Gateway: POST /api/v1/orders (Create Order)
    Gateway->>Order: Order generated (Status: STAGED/PENDING)
    Student->>Gateway: POST /api/v1/payments/create
    Gateway->>Payment: Payment initiated (TxnId created)
    Payment->>DB: Save Payment (Status: PENDING)
    PayU-->>Payment: POST /api/v1/payments/callback/success (SHA-512 Hash)
    Payment->>Payment: Validate SHA-512 hash against Secret Salt
    Payment->>DB: Update Payment Status to SUCCESS
    Payment->>Course: POST /api/v1/enrollments/internal/enroll
    Course->>DB: Insert row into enrollment table
    Order->>DB: Update Order Status to COMPLETED
```

---

## 3. Cryptographic Signature Mechanics

PayU requires double-hash verification to guarantee transaction authenticity:

### A. Merchant Request Hash (Forward Hash)
```text
SHA-512(key|txnid|amount|productinfo|firstname|email|udf1|udf2|udf3|udf4|udf5||||||salt)
```

### B. PayU Callback Hash (Reverse Hash)
```text
SHA-512(salt|status|||||||||||email|firstname|productinfo|amount|txnid|key)
```

### C. Live Test Verification
- **Merchant Key:** `XidEdD`
- **Merchant Salt:** `4JPMTxOzkJMchiHLrdFcSgkcXTuzx1Bd`
- **Txn ID:** `1d23d8203c9248c8b1bf1e9b26bd20391793976676410`
- **Amount:** `2624.25`
- **Status:** `success`
- **First Name:** `StudentA`
- **Email:** `student_suite_a_...@cyberlearnix.test`
- **Computed SHA-512 Hash:** Successfully verified by `PayUHashService.java`.
- **Tampered Hash Test:** Supplying an altered hash caused immediate rejection with **`HTTP 400 Bad Request`** ("Invalid PayU hash"). Payment status in the database remained `PENDING`.

---

## 4. State Machine & Idempotency Audit

1. **Duplicate Callback Idempotency:** When the identical valid callback was dispatched a second time, `PaymentService.java` detected `payment.getStatus() == PaymentStatus.SUCCESS` and returned immediately without duplicating enrollment or creating multiple invoices.
2. **State Protection:** `PaymentService.java` strictly prohibits promoting a payment with status `FAILED` to `SUCCESS` on late callbacks.
3. **Enrollment Boundary:** Student enrollment in the course was confirmed in `lms_course_db.enrollment` only **after** the cryptographic callback was verified.

---

## 5. Architectural Recommendation

In `JwtAuthenticationFilter.java` of `api-gateway`, ensure that external webhook paths:
- `/api/v1/payments/callback/**`
- `/api/v1/payments/payu/callback`
are registered under `PUBLIC_PATHS` so that external callbacks from PayU servers (which carry SHA-512 signatures rather than user JWTs) are admitted without requiring an Authorization header.
