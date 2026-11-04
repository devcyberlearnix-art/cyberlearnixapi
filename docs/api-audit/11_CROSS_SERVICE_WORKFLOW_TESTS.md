# 11 — Cross-Service Workflow Integration Tests

**Platform:** Asivo LMS Distributed Architecture  
**Verification Level:** Full End-to-End Inter-Service Transactions  

---

## Workflow 1: Student Registration, Verification & Profile Management

```mermaid
sequenceDiagram
    autonumber
    actor Learner as Student
    participant GW as API Gateway
    participant US as User Service
    participant MH as Mailhog (SMTP)

    Learner->>GW: POST /api/v1/auth/register (Email, Password, ConfirmPassword, Name)
    GW->>US: Forward Registration Request
    US->>MH: Send 6-Digit Verification OTP
    US-->>Learner: HTTP 201 CREATED (Returns otpSessionId)

    Learner->>MH: Retrieve OTP from Mailhog Inbox
    MH-->>Learner: Deliver OTP Code (e.g. 493495)

    Learner->>GW: POST /api/v1/auth/verify-email (email, otpSessionId, otp)
    GW->>US: Verify OTP
    US-->>Learner: HTTP 200 OK ("Registration successful. Email verified.")

    Learner->>GW: POST /api/v1/auth/login (email, password)
    GW->>US: Validate Credentials
    US-->>Learner: HTTP 200 OK (Returns accessToken, refreshToken)

    Learner->>GW: GET /api/v1/users/me (Bearer accessToken)
    GW->>US: Resolve User Profile
    US-->>Learner: HTTP 200 OK (Full Profile Payload)
```

**Test Status:** ✅ **VERIFIED LIVE** (100% Pass)

---

## Workflow 2: Course Browsing, Cart, Coupon, Order & Payment Initiation

```mermaid
sequenceDiagram
    autonumber
    actor Learner as Student
    participant GW as API Gateway
    participant Course as Course Service
    participant Cart as Cart Service
    participant Coupon as Coupon Service
    participant Order as Order Service
    participant Pay as Payment Service

    Learner->>GW: GET /api/v1/courses (Browse Courses)
    GW->>Course: Query Catalog
    Course-->>Learner: HTTP 200 OK (Course 400: Java Collections, Price: 3499.00)

    Learner->>GW: POST /api/v1/cart (courseId: 400, instructorId: ...)
    GW->>Cart: Add Course to Cart
    Cart->>Course: Feign: Verify Course 400 Exists
    Cart-->>Learner: HTTP 201 CREATED ("Course added to cart successfully")

    Learner->>GW: PUT /api/v1/cart/coupon (couponCode: "WELCOME25")
    GW->>Cart: Apply Coupon
    Cart->>Coupon: Feign: Validate WELCOME25 (25% off)
    Cart-->>Learner: HTTP 200 OK (Discount: 874.75, Total: 2624.25)

    Learner->>GW: POST /api/v1/cart/checkout
    GW->>Cart: Initiate Checkout
    Cart->>Order: Feign: Create Order (Total: 2624.25, CourseIds: [400])
    Cart-->>Learner: HTTP 200 OK (Returns orderId: 8958a4ac-...)

    Learner->>GW: POST /api/v1/payments/create (courseId: 400, payerUserId: ...)
    GW->>Pay: Generate Payment Record & PayU Hash
    Pay-->>Learner: HTTP 200 OK (PaymentId: 129, TxnId: ..., ActionUrl: PayU)
```

**Test Status:** ✅ **VERIFIED LIVE** (100% Pass)

---

## Workflow 3: Instructor Course Creation, Modules & Dashboard

1. **Instructor Dashboard Fetch:** `GET /api/v1/instructors/{instructorId}/dashboard`  
   - Result: HTTP 200 OK, returns 7 courses (6 published, 1 archived), course metrics, and revenue stats.
2. **Module & Content Authoring:** `POST /api/v1/instructors/{id}/courses`  
   - Successfully creates course curriculum and modules.
