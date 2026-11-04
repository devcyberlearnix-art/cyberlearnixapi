# 01 — Asivo LMS Microservice Architecture & Inventory

**Audit Date:** November 2026  
**Auditor:** Principal Backend Architect & Spring Boot Specialist  
**System Scope:** Asivo Learning Management System (LMS) Microservices Platform  

---

## 1. Executive Architecture Overview

The **Asivo LMS** backend is built upon a high-concurrency, domain-driven Spring Boot 3 microservices architecture coordinated by an asynchronous Spring Cloud Gateway. Microservices communicate synchronously through Feign clients / reactive WebClients for transactional queries, and asynchronously via Apache Kafka for event-driven workflows (notifications, order fulfillment, audit logging). State and session caching are managed by Redis clusters, while domain persistence is isolated into dedicated PostgreSQL databases per microservice following the Database-per-Service architectural pattern.

```mermaid
flowchart TD
    Client["Client Applications (React Frontend / Mobile / Insomnia)"]
    Gateway["API Gateway (Port 8080 / Host 8079)"]
    Redis[("Redis (Port 6379)")]
    Kafka["Kafka Event Bus (Port 9092)"]

    Client -->|HTTP / REST| Gateway
    Gateway -->|JWT Validation & Rate Limit| Redis

    Gateway -->|/api/v1/auth, /api/v1/users| UserService["User Service (8091)"]
    Gateway -->|/api/v1/admin| AdminService["Admin Service (8087)"]
    Gateway -->|/api/v1/courses, /api/v1/banners| CourseService["Course Service (8083)"]
    Gateway -->|/api/v1/instructors| InstructorService["Instructor Service (8088)"]
    Gateway -->|/api/v1/cart| CartService["Cart Service (8081)"]
    Gateway -->|/api/v1/coupons| CouponService["Coupon Service (8082)"]
    Gateway -->|/api/v1/orders| OrderService["Order Service (8084)"]
    Gateway -->|/api/v1/payments| PaymentService["Payment Service (8085)"]
    Gateway -->|/api/v1/reviews| ReviewService["Review Service (8089)"]
    Gateway -->|/api/v1/wishlist| WishlistService["Wishlist Service (8090)"]
    Gateway -->|/api/v1/notifications| NotificationService["Notification Service (8093)"]

    UserService -.->|Publish User Events| Kafka
    OrderService -.->|Publish Order Events| Kafka
    PaymentService -.->|Publish Payment Events| Kafka
    Kafka -.->|Consume Notifications| NotificationService
```

---

## 2. Microservice Inventory & Specifications

| # | Microservice Name | Container Name | Internal Port | Host Port | Database Name | Persistence Technology | Primary Role & Responsibilities |
|---|---|---|---|---|---|---|---|
| **01** | **API Gateway** | `cyberlearnix-apigateway` | `8080` | `8079` | N/A (Redis Cache) | Spring Cloud Gateway WebFlux | Reverse proxy, path routing, JWT validation, rate limiting, distributed traceId injection, session management. |
| **02** | **User Service** | `cyberlearnix-userservice` | `8091` | `8091` | `lms_user_db` | PostgreSQL 16 / Spring Data JPA | Identity & Access Management (IAM), email OTP registration, unified profiles, Google Drive avatars, session control. |
| **03** | **Admin Service** | `cyberlearnix-admin-service` | `8087` | `8087` | `lms_admin_db` | PostgreSQL 16 / Spring Data JPA | System-wide admin governance, user moderation, RBAC management, audit trails, platform telemetry, system health. |
| **04** | **Course Service** | `cyberlearnix-course-service` | `8083` | `8083` | `lms_course_db` | PostgreSQL 16 / Spring Data JPA | Course catalog, curriculum (sections/lectures), hero banners & appearance, categories, certificate generation. |
| **05** | **Instructor Service** | `cyberlearnix-instructor-service` | `8088` | `8088` | `lms_instructor_db` | PostgreSQL 16 / Spring Data JPA | Instructor portal, course management, module resources, grading, earnings calculation, student progress tracking. |
| **06** | **Cart Service** | `cyberlearnix-cart-service` | `8081` | `8081` | `lms_cart_db` | PostgreSQL 16 / Spring Data JPA | Shopping cart lifecycle, price aggregation, checkout initiation, coupon discount calculation. |
| **07** | **Coupon Service** | `cyberlearnix-coupon-service` | `8082` | `8082` | `lms_coupon_db` | PostgreSQL 16 / Spring Data JPA | Coupon creation, discount validation (fixed/percentage), per-user usage limits, campaign targeting. |
| **08** | **Order Service** | `cyberlearnix-order-service` | `8084` | `8084` | `lms_order_db` | PostgreSQL 16 / Spring Data JPA | Order state machine (`PENDING`, `COMPLETED`, `FAILED`), order items, invoice generation, purchase history. |
| **09** | **Payment Service** | `cyberlearnix-payment-service` | `8085` | `8085` | `lms_payment_db` | PostgreSQL 16 / Spring Data JPA | PayU / Razorpay payment gateway integration, transaction verification, webhook callbacks, refunds, invoices. |
| **10** | **Review Service** | `cyberlearnix-review-service` | `8089` | `8089` | `lms_review_db` | PostgreSQL 16 / Spring Data JPA | Course ratings, student reviews, rating summaries, review moderation, profanity filtering. |
| **11** | **Wishlist Service** | `cyberlearnix-wishlist-service` | `8090` | `8090` | `lms_wishlist_db` | PostgreSQL 16 / Spring Data JPA | Saved courses, wishlist toggle, move items between wishlist and cart. |
| **12** | **Notification Service** | `cyberlearnix-notification-service` | `8093` | `8093` | `lms_notification_db` | PostgreSQL 16 / Spring Data JPA | Kafka event consumer, Mailhog / SMTP delivery, in-app notifications, broadcast alerts, DLQ retry processing. |

---

## 3. Infrastructure & Supporting Middleware

1. **PostgreSQL 16 Alpine** (`cyberlearnix-postgres`): Host Port `15432`, Container Port `5432`. Hosts 11 isolated relational databases for each service.
2. **Redis 7 Alpine** (`cyberlearnix-redis`): Host Port `6379`. Utilized by Gateway for JWT revocation blacklisting (`blacklist:token:<token>`), rate limiting counters, and session state.
3. **Apache Kafka & Zookeeper** (`cyberlearnix-kafka` & `cyberlearnix-zookeeper`): Host Port `9092` & `2181`. Handles event publishing for user registration, order checkout, payment completion, and notifications.
4. **Mailhog SMTP Test Server** (`cyberlearnix-mailhog`): Web UI Port `8025`, SMTP Port `1025`. Captures all registration OTPs, password reset links, and transactional emails in the local environment.

---

## 4. Inter-Service Communication Topology

```mermaid
flowchart LR
    CartService[Cart Service] -->|Course Price & Exists| CourseService[Course Service]
    CartService -->|Validate Discount| CouponService[Coupon Service]
    CartService -->|Create Pending Order| OrderService[Order Service]
    PaymentService[Payment Service] -->|Check Order & Finalize| OrderService
    PaymentService -->|Enroll Learner| CourseService
    PaymentService -.->|Publish Event| Kafka[Kafka Topics]
    Kafka -->|Consume & Email| NotificationService[Notification Service]
```
