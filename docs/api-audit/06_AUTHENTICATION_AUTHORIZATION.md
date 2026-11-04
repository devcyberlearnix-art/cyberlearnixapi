# 06 — Authentication & Authorization Forensic Audit

**Security Architecture:** Stateless JWT Bearer Authentication with Distributed Token Revocation  
**Token Header:** `Authorization: Bearer <token>`  
**Security Gateway Filter:** `JwtAuthenticationFilter.java`  

---

## 1. Security Flow Architecture

```mermaid
sequenceDiagram
    autonumber
    actor Client as User / Insomnia
    participant GW as API Gateway (Port 8080)
    participant Redis as Redis Cache
    participant MS as Downstream Microservice

    Client->>GW: Request with Bearer Token in Authorization Header
    GW->>GW: Check if Path is in PUBLIC_PATHS
    alt Path is Public
        GW->>MS: Forward Request
    else Path is Protected
        GW->>Redis: Check Token Blacklist (blacklist:token:<token>)
        alt Token is Blacklisted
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

## 2. Role Hierarchy & Access Control

Asivo LMS enforces 4 primary system roles:
1. `MAIN_ADMIN`: Full unrestricted system access across all microservices, user governance, banner configuration, platform telemetry.
2. `SUB_ADMIN`: Delegated service administration (course moderation, review auditing).
3. `INSTRUCTOR`: Course creation, section/lecture authoring, module resource uploads, student grading, earnings reports.
4. `STUDENT`: Course browsing, cart checkout, payment processing, enrollment, quiz attempts, review submissions.

---

## 3. Header Propagation via API Gateway

The Gateway's `JwtAuthenticationFilter` unpacks the JWT and injects standardized downstream headers:

| Injected Header | Source Claim in JWT | Example Value | Downstream Usage |
|---|---|---|---|
| `X-User-Id` | `sub` or `userId` | `66f8d2e4-557a-4d7f-b5f2-c182d5b3ee7b` | Identifies authenticated caller without reparsing JWT |
| `X-User-Roles` | `roles` or `role` | `ROLE_STUDENT` / `MAIN_ADMIN` | Spring Security authority assignment |
| `X-User-Email` | `email` | `dev.cyberlearnix@gmail.com` | Audit logging and communication |
| `X-Session-Id` | `sessionId` | `ed195268-9ec7-4634-84ba-e81d3d2d3b35` | Concurrent session verification |
| `Authorization` | Pass-through | `Bearer eyJhbGciOi... ` | Forwarded for downstream Feign auth |
