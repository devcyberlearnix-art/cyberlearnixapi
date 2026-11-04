# 07 — API Gateway Routing Verification

**Gateway Implementation:** Spring Cloud Gateway (Reactive WebFlux)  
**Configuration File:** `api-gateway/src/main/resources/application.yml`  
**Gateway Host Port:** `8079` (Host) / `8080` (Container)  

---

## 1. Route Precedence & Ordering Rules

In Spring Cloud Gateway, route evaluation is sequential. Specific path predicates MUST precede catch-all routes to avoid premature interception:

1. `/api/v1/admin/banners/**` -> **Course Service** (Precedes `/api/v1/admin/**` -> Admin Service)
2. `/api/v1/admin/reviews/**` -> **Review Service** (Precedes Admin Service)
3. `/api/v1/admin/broadcast`, `/api/v1/admin/reprocess-dlq` -> **Notification Service**
4. `/api/v1/admin/instructors/**` -> **User Service** (Instructor application governance)
5. `/api/v1/users/me/notifications` -> **Notification Service** (Precedes `/api/v1/users/**` -> User Service)
6. `/api/v1/instructors/applications/**` -> **User Service** (Precedes `/api/v1/instructors/**` -> Instructor Service)

---

## 2. Gateway Route Inventory

| Route ID | Path Predicates | Downstream Destination URI | StripPrefix Filter | Precedence Criticality |
|---|---|---|---|---|
| `bannerservice-admin` | `/api/v1/admin/banners/**` | `lb://courseservice` | 0 | HIGH (must precede admin-service) |
| `reviewservice-admin` | `/api/v1/admin/reviews/**` | `lb://reviewservice` | 0 | HIGH (must precede admin-service) |
| `adminservice` | `/api/v1/admin/**` | `lb://adminservice` | 0 | MEDIUM |
| `userservice-instructors` | `/api/v1/instructors/applications/**` | `lb://userservice` | 0 | HIGH (must precede instructor-service) |
| `instructorservice` | `/api/v1/instructors/**` | `lb://instructorservice` | 0 | MEDIUM |
| `notifications-user` | `/api/v1/users/me/notifications` | `lb://notificationservice` | 0 | HIGH (must precede user-service) |
| `userservice` | `/api/v1/users/**`, `/api/v1/auth/**` | `lb://userservice` | 0 | LOW |
| `courseservice` | `/api/v1/courses/**`, `/api/v1/banners/**` | `lb://courseservice` | 0 | LOW |
| `cartservice` | `/api/v1/cart/**` | `lb://cartservice` | 0 | LOW |
| `couponservice` | `/api/v1/coupons/**` | `lb://couponservice` | 0 | LOW |
| `orderservice` | `/api/v1/orders/**` | `lb://orderservice` | 0 | LOW |
| `paymentservice` | `/api/v1/payments/**` | `lb://paymentservice` | 0 | LOW |
| `paymentservice-test` | `/test/**` | `lb://paymentservice` | 0 | LOW |
| `wishlistservice` | `/api/v1/wishlist/**` | `lb://wishlistservice` | 0 | LOW |
| `reviewservice` | `/api/v1/reviews/**` | `lb://reviewservice` | 0 | LOW |
| `notificationservice` | `/api/v1/notifications/**` | `lb://notificationservice` | 0 | LOW |
