# ASIVO LMS — CROSS-USER AUTHORIZATION & IDOR AUDIT REPORT

**Adversarial Security Assessment & Object-Level Permission Verification**
**Microservices:** User Service, Notification Service, Order Service, Course Service, Review Service, Admin Service
**Date:** November 6, 2026

---

## 1. Executive Summary

Insecure Direct Object Reference (IDOR) vulnerabilities pose severe risks in multi-tenant learning platforms, enabling malicious users to compromise peer privacy, tamper with progress, or manipulate billing records.

This assessment deployed **four isolated security personas**:
- **Student A** (`student_suite_a_...`)
- **Student B** (`student_suite_b_...`)
- **Instructor A** (`instructor04@cyberlearnix.test`)
- **Instructor B** (`instructor_suite_b_...`)

Every cross-user boundary was evaluated against explicit adversarial attack scenarios.

---

## 2. Test Matrix & Results

| Vector ID | Scenario | Actor | Target Resource | Expected | Actual | Result | Enforcement Layer |
| :--- | :--- | :--- | :--- | :---: | :---: | :---: | :--- |
| **IDOR-01** | Cross-User Profile Read | Student A | Student B Profile (`/api/v1/users/{idB}`) | `403` | `403` | **PASS** | `UserController.authorizeAdminOrSelf` |
| **IDOR-02** | Cross-User Notification Feed | Student A | Student B Feed (`/api/v1/notifications/user/{idB}`) | `403` | `403` | **PASS** | `NotificationController.validateAccess` |
| **IDOR-03A**| Cross-User Orders via User ID | Student A | Student B Orders (`/api/v1/orders/user/{idB}`) | `403` | `403` | **PASS** | Spring Security `hasAnyRole('ADMIN')` |
| **IDOR-03B**| Cross-User Order Direct Access| Student B | Student A Order ID (`/api/v1/orders/{orderIdA}`) | `404` | `404` | **PASS** | `OrderService.getOrderForUser` |
| **IDOR-04** | Review Submission without Enrollment | Student B | Course 321 Review (`/api/v1/reviews`) | `403` | `403` | **PASS** | `ReviewService.createReview` |
| **IDOR-05** | Cross-Instructor Course Mutation | Instructor B| Course 318 Mutation (`/api/v1/courses/318`) | `403` | `403` | **PASS** | `CourseSecurityService.validateCourseOwnership` |
| **IDOR-06** | Student Mutating User Status | Student A | Student B Status (`/api/v1/users/{idB}/status`) | `403` | `403` | **PASS** | `UserController.authorizeAdminRole` |
| **IDOR-07** | Student Mutating Admin Banners | Student A | Banner Creation (`/api/v1/banners`) | `403` | `403` | **PASS** | Gateway & Admin RBAC Filters |
| **IDOR-08** | Enrollment Impersonation | Student A | Direct Student B Enrollment | Prevented | Prevented | **PASS** | Context-derived SecurityPrincipal |
| **IDOR-09** | Progress Manipulation | Student A | Student B Progress Update | Prevented | Prevented | **PASS** | Context-derived SecurityPrincipal |

---

## 3. Deep Dive on Remediated Gaps

### A. User Profile IDOR Remediation
Before remediation, `GET /api/v1/users/{id}` returned full profile DTOs for any valid UUID.
Remediation implemented in `UserController.java`:
```java
private void authorizeAdminOrSelf(HttpServletRequest request, UUID targetUserId) {
    String token = extractToken(request);
    String role = unifiedJwtService.extractRole(token);
    boolean isAdmin = "MAIN_ADMIN".equals(role) || "SUB_ADMIN".equals(role) || "ADMIN".equals(role);
    if (isAdmin) return;

    String callerUserId = unifiedJwtService.extractUserId(token);
    if (targetUserId == null || callerUserId == null || !callerUserId.equals(targetUserId.toString())) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: cannot view another user's profile");
    }
}
```

### B. Notification Feed IDOR Remediation
Before remediation, `GET /api/v1/notifications/user/{userId}` returned notifications for any user ID.
Remediation implemented in `NotificationController.java`:
```java
private void validateAccessToUserNotifications(String requestedUserId) {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().toUpperCase().contains("ADMIN"));
    if (isAdmin) return;

    String callerId = auth.getPrincipal() != null ? auth.getPrincipal().toString() : "";
    if (!callerId.equalsIgnoreCase(requestedUserId)) {
        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied: cannot view another user's notifications");
    }
}
```

---

## 4. Conclusion

All identified IDOR vectors have been successfully identified, remediated, built, deployed, and regression-tested. The application enforces strict object-level and function-level access control.
