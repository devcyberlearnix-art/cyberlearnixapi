# 04 — Authentication Architecture & RBAC Access Matrix

**Authentication Engine:** Stateless JSON Web Tokens (JWT) via Spring Cloud Gateway  
**Header Contract:** `Authorization: Bearer <accessToken>`  
**Token Blacklisting:** Redis `blacklist:token:<token>` (Logout & Session Invalidation)  

---

## 1. Security Architecture & Header Propagation

```mermaid
sequenceDiagram
    autonumber
    actor Client as User / Insomnia
    participant GW as API Gateway (Port 8080)
    participant Redis as Redis Cache
    participant MS as Microservice

    Client->>GW: Request with Bearer Token in Authorization Header
    GW->>GW: Check PUBLIC_PATHS
    alt Path is Public
        GW->>MS: Forward Request Directly
    else Path is Protected
        GW->>Redis: Check Blacklist (blacklist:token:<token>)
        alt Token Blacklisted
            GW-->>Client: 401 UNAUTHORIZED ("Token has been logged out")
        else Token Valid
            GW->>GW: Decode Claims (userId, email, role, sessionId)
            GW->>GW: Inject Forwarding Headers (X-User-Id, X-User-Roles, X-User-Email)
            GW->>MS: Forward Request with Mutated Headers
            MS->>MS: ServiceAuthFilter validates X-User-Id & PreAuthorize
            MS-->>Client: 200 OK Response
        end
    end
```

---

## 2. Roles & Permissions Matrix

| Role Name | Authority String | Description | Key Accessible Domains |
|---|---|---|---|
| `MAIN_ADMIN` | `ROLE_MAIN_ADMIN` | Unrestricted platform control plane | User moderation, banner controls, site settings, telemetry, reports |
| `SUB_ADMIN` | `ROLE_SUB_ADMIN` | Delegated service administrator | Course approval, review moderation |
| `INSTRUCTOR` | `ROLE_INSTRUCTOR` | Verified course author | Course CRUD, section/lecture management, grading, earnings |
| `STUDENT` | `ROLE_STUDENT` | Verified learner | Catalog browsing, cart, checkout, payments, quizzes, reviews |

---

## 3. Public Endpoints Whitelist

The Gateway's `JwtAuthenticationFilter` maintains the public endpoint whitelist:
- `/api/v1/public/**`, `/adminservice/api/v1/public/**`
- `/api/v1/admin/login`, `/api/v1/admin/register`
- `/api/v1/auth/login`, `/api/v1/auth/register`, `/api/v1/auth/verify-email`
- `/api/v1/auth/refresh`, `/api/v1/auth/password/**`
- `/api/v1/courses`, `/api/v1/courses/*`, `/api/v1/courses/*/details`
- `/api/v1/banners`, `/api/v1/banners/**`
- `/api/v1/reviews/course/**`
- `/actuator/**`, `/health/**`
