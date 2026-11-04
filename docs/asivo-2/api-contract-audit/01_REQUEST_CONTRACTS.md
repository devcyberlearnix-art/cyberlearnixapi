# 01 — Asivo LMS Request Contracts & Payload Specifications

**Audit Scope:** Real Java DTOs, Bean Validation Annotations, and Enum Values  
**Total Unique Request DTOs Documented:** 110  

---

## 1. Request Contract Rules

1. **Strict Type Adherence:** Field names, data types, and nullability are mapped directly from Java source definitions.
2. **Enum Constraints:** Enum fields strictly enforce defined constants (e.g., `MAIN_ADMIN`, `SUB_ADMIN`, `INSTRUCTOR`, `STUDENT`, `PERCENTAGE`, `FIXED`).
3. **No Injected Server-Generated Properties:** Properties such as `id`, `createdAt`, `updatedAt`, and `hash` are server-managed and must NOT be provided in request bodies.
4. **Conditional Validation:** Complex workflows (e.g. registration requiring `confirmPassword` to match `password`, payment creation prohibiting manual `amount`) are explicitly identified.

---

## 2. Exhaustive Request Contracts

### 1. `POST {{ _.baseUrl }}/api/v1/admin/banners`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminBannerController.createBanner`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `Object>`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 2. `POST {{ _.baseUrl }}/api/v1/admin/register`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.register`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminRegisterRequest`

```json
{
  "email": "user@example.com",
  "password": "Password@123",
  "confirmPassword": "Password@123",
  "assignedService": "sample assignedService",
  "firstName": "John",
  "lastName": "Doe",
  "mobileNumber": "9876543210",
  "alternateMobileNumber": "9876543210"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `password` | `String` | No | None | Field constraint defined in DTO |
| `confirmPassword` | `String` | No | None | Field constraint defined in DTO |
| `assignedService` | `String` | No | None | Field constraint defined in DTO |
| `firstName` | `String` | No | None | Field constraint defined in DTO |
| `lastName` | `String` | No | None | Field constraint defined in DTO |
| `mobileNumber` | `String` | No | None | Field constraint defined in DTO |
| `alternateMobileNumber` | `String` | No | None | Field constraint defined in DTO |

---

### 3. `POST {{ _.baseUrl }}/api/v1/admin/login`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.login`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminLoginRequest`

```json
{
  "email": "user@example.com",
  "password": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `password` | `String` | No | None | Field constraint defined in DTO |

---

### 4. `POST {{ _.baseUrl }}/api/v1/admin/login/otp/request`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.requestLoginOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LoginOtpRequest`

```json
{
  "email": "user@example.com"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |

---

### 5. `POST {{ _.baseUrl }}/api/v1/admin/login/otp/verify`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.verifyLoginOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LoginOtpVerifyRequest`

```json
{
  "email": "user@example.com",
  "otp": "sample otp",
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `otp` | `String` | No | None | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 6. `POST {{ _.baseUrl }}/api/v1/admin/login/otp/resend`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.resendLoginOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ResendOtpRequest`

```json
{
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 7. `POST {{ _.baseUrl }}/api/v1/admin/password/forgot`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.forgotPassword`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ForgotPasswordRequest`

```json
{
  "email": "user@example.com"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |

---

### 8. `POST {{ _.baseUrl }}/api/v1/admin/password/verify-otp`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.verifyPasswordOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VerifyOtpRequest`

```json
{
  "email": "user@example.com",
  "otp": "sample otp",
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `otp` | `String` | No | None | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 9. `POST {{ _.baseUrl }}/api/v1/admin/password/reset`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.resetPassword`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PasswordResetRequest`

```json
{
  "email": "user@example.com",
  "otp": "sample otp",
  "otpSessionId": "sample-uuid-1234",
  "newPassword": "Password@123",
  "confirmPassword": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `otp` | `String` | No | None | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |
| `newPassword` | `String` | No | None | Field constraint defined in DTO |
| `confirmPassword` | `String` | No | None | Field constraint defined in DTO |

---

### 10. `GET {{ _.baseUrl }}/api/v1/admin/profile`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminController.updateProfile`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdateAdminProfileRequest`

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "profilePhoto": "sample profilePhoto",
  "coverPhoto": "sample coverPhoto",
  "mobileNumber": "9876543210",
  "preferredLanguage": "sample preferredLanguage",
  "city": "sample city",
  "state": "sample state",
  "country": "sample country"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `firstName` | `String` | No | @Size(min = 1, max = 50, message = "firstName must be between 1 and 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "firstName contains invalid characters") | Field constraint defined in DTO |
| `lastName` | `String` | No | @Size(min = 1, max = 50, message = "lastName must be between 1 and 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "lastName contains invalid characters") | Field constraint defined in DTO |
| `profilePhoto` | `String` | No | None | Field constraint defined in DTO |
| `coverPhoto` | `String` | No | @Size(max = 500, message = "coverPhoto URL must not exceed 500 characters") | Field constraint defined in DTO |
| `mobileNumber` | `String` | No | @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "mobileNumber must be a valid phone number") | Field constraint defined in DTO |
| `preferredLanguage` | `String` | No | @ValidLanguage | Field constraint defined in DTO |
| `city` | `String` | No | @Size(max = 50, message = "city must not exceed 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "city contains invalid characters") | Field constraint defined in DTO |
| `state` | `String` | No | @Size(max = 50, message = "state must not exceed 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "state contains invalid characters") | Field constraint defined in DTO |
| `country` | `String` | No | @Size(max = 50, message = "country must not exceed 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "country contains invalid characters") | Field constraint defined in DTO |

---

### 11. `POST {{ _.baseUrl }}/api/v1/admin/email/change-request`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminEmailChangeController.initiateEmailChange`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminEmailChangeRequestDto`

```json
{
  "newEmail": "user@example.com",
  "password": "Password@123",
  "reAuthOtpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `newEmail` | `String` | **YES** | @NotBlank(message = "New email is required."), @Email(message = "New email must be a valid email address.") | Field constraint defined in DTO |
| `password` | `String` | No | None | Field constraint defined in DTO |
| `reAuthOtpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 12. `POST {{ _.baseUrl }}/api/v1/admin/email/verify-old`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminEmailChangeController.verifyOldEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminVerifyOldEmailDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Field constraint defined in DTO |

---

### 13. `POST {{ _.baseUrl }}/api/v1/admin/email/verify-new`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminEmailChangeController.verifyNewEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminVerifyNewEmailDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Field constraint defined in DTO |

---

### 14. `POST {{ _.baseUrl }}/api/v1/admin/email/resend-otp`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminEmailChangeController.resendEmailChangeOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminResendEmailChangeOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otpSessionId": "sample-uuid-1234",
  "target": "sample target"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |
| `target` | `String` | No | None | Field constraint defined in DTO |

---

### 15. `POST {{ _.baseUrl }}/api/v1/admin/change-password`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminPasswordChangeController.initiatePasswordChange`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminPasswordChangeDto`

```json
{
  "oldPassword": "Password@123",
  "newPassword": "Password@123",
  "confirmPassword": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `oldPassword` | `String` | **YES** | @NotBlank(message = "Old password is required.") | Field constraint defined in DTO |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required.") | Field constraint defined in DTO |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required.") | Field constraint defined in DTO |

---

### 16. `POST {{ _.baseUrl }}/api/v1/admin/change-password/verify-otp`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminPasswordChangeController.verifyPasswordOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VerifyAdminPasswordOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Field constraint defined in DTO |

---

### 17. `POST {{ _.baseUrl }}/api/v1/admin/change-password/resend-otp`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminPasswordChangeController.resendPasswordOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AdminResendPasswordOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 18. `PUT {{ _.baseUrl }}/api/v1/admin/users/{id}/status`

- **Microservice:** `admin-service`
- **Controller Method:** `AdminUserController.updateUserStatus`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdateUserStatusRequest`

```json
{
  "status": "ACTIVE",
  "applicationStatus": "ACTIVE"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `status` | `String` | No | None | Field constraint defined in DTO |
| `applicationStatus` | `String` | No | None | Field constraint defined in DTO |

---

### 19. `POST {{ _.baseUrl }}/api/v1/admin/testimonials`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsAuxiliaryAdminController.createTestimonial`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CmsTestimonial`

```json
{
  "id": {},
  "authorName": "sample authorName",
  "authorRole": "sample authorRole",
  "avatarUrl": "https://example.com/asset.png",
  "content": "sample content",
  "rating": 10.5,
  "company": "sample company",
  "displayOrder": 1,
  "isVisible": true,
  "createdAt": "2026-11-05T00:00:00Z"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id, @GeneratedValue(strategy = GenerationType.UUID) | Field constraint defined in DTO |
| `authorName` | `String` | No | @Column(name = "author_name", nullable = false, length = 100) | Field constraint defined in DTO |
| `authorRole` | `String` | No | @Column(name = "author_role", length = 100) | Field constraint defined in DTO |
| `avatarUrl` | `String` | No | @Column(name = "avatar_url", length = 500) | Field constraint defined in DTO |
| `content` | `String` | No | @Column(nullable = false, columnDefinition = "TEXT") | Field constraint defined in DTO |
| `rating` | `Double` | No | None | Field constraint defined in DTO |
| `company` | `String` | No | @Column(length = 100) | Field constraint defined in DTO |
| `displayOrder` | `Integer` | No | None | Field constraint defined in DTO |
| `isVisible` | `Boolean` | No | None | Field constraint defined in DTO |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Field constraint defined in DTO |

---

### 20. `PUT {{ _.baseUrl }}/api/v1/admin/website-stats`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsAuxiliaryAdminController.updateStatistics`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `List<CmsWebsiteStatistic>`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 21. `PUT {{ _.baseUrl }}/api/v1/admin/site-settings`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsAuxiliaryAdminController.updateSiteSettings`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `String>`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 22. `PUT {{ _.baseUrl }}/api/v1/admin/seo/{pageKey}`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsAuxiliaryAdminController.updateSeoMetadata`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CmsSeoMetadata`

```json
{
  "id": {},
  "pageKey": "sample pageKey",
  "title": "Sample Title",
  "description": "Detailed description text.",
  "keywords": "sample keywords",
  "canonicalUrl": "https://example.com/asset.png",
  "ogTitle": "Sample Title",
  "ogDescription": "Detailed description text.",
  "ogImage": "sample ogImage",
  "robotsDirective": "sample robotsDirective",
  "updatedAt": "2026-11-05T00:00:00Z"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id, @GeneratedValue(strategy = GenerationType.UUID) | Field constraint defined in DTO |
| `pageKey` | `String` | No | @Column(name = "page_key", nullable = false, unique = true, length = 50) | Field constraint defined in DTO |
| `title` | `String` | No | @Column(length = 200) | Field constraint defined in DTO |
| `description` | `String` | No | @Column(columnDefinition = "TEXT") | Field constraint defined in DTO |
| `keywords` | `String` | No | @Column(length = 500) | Field constraint defined in DTO |
| `canonicalUrl` | `String` | No | @Column(name = "canonical_url", length = 500) | Field constraint defined in DTO |
| `ogTitle` | `String` | No | @Column(name = "og_title", length = 200) | Field constraint defined in DTO |
| `ogDescription` | `String` | No | @Column(name = "og_description", columnDefinition = "TEXT") | Field constraint defined in DTO |
| `ogImage` | `String` | No | @Column(name = "og_image", length = 500) | Field constraint defined in DTO |
| `robotsDirective` | `String` | No | None | Field constraint defined in DTO |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Field constraint defined in DTO |

---

### 23. `PUT {{ _.baseUrl }}/api/v1/admin/landing-page/hero`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsHeroAdminController.updateHero`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `HeroDto`

```json
{
  "badgeText": "sample badgeText",
  "verificationLabel": "sample verificationLabel",
  "heading": "sample heading",
  "headingEmphasis": "sample headingEmphasis",
  "description": "Detailed description text.",
  "primaryCta": {
    "label": "sample label",
    "destination": "sample destination",
    "visible": true
  },
  "secondaryCta": {
    "label": "sample label",
    "destination": "sample destination",
    "visible": true
  },
  "searchPlaceholder": "sample searchPlaceholder",
  "searchVisible": true,
  "textAlignment": "sample textAlignment",
  "backgroundImageUrl": "https://example.com/asset.png",
  "mobileImageUrl": "9876543210",
  "sectionVisible": true
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `badgeText` | `String` | No | None | Field constraint defined in DTO |
| `verificationLabel` | `String` | No | None | Field constraint defined in DTO |
| `heading` | `String` | No | None | Field constraint defined in DTO |
| `headingEmphasis` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | None | Field constraint defined in DTO |
| `primaryCta` | `CtaDto` | No | None | Field constraint defined in DTO |
| `secondaryCta` | `CtaDto` | No | None | Field constraint defined in DTO |
| `searchPlaceholder` | `String` | No | None | Field constraint defined in DTO |
| `searchVisible` | `boolean` | No | None | Field constraint defined in DTO |
| `textAlignment` | `String` | No | None | Field constraint defined in DTO |
| `backgroundImageUrl` | `String` | No | None | Field constraint defined in DTO |
| `mobileImageUrl` | `String` | No | None | Field constraint defined in DTO |
| `sectionVisible` | `boolean` | No | None | Field constraint defined in DTO |

---

### 24. `PATCH {{ _.baseUrl }}/api/v1/admin/landing-page/hero/status`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsHeroAdminController.setHeroVisibility`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VisibilityRequest`

```json
{
  "isVisible": true
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `isVisible` | `Boolean` | No | None | Field constraint defined in DTO |

---

### 25. `POST {{ _.baseUrl }}/api/v1/admin/landing-page/publish`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsLandingPageAdminController.publishPage`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PublishRequest`

```json
{
  "changeSummary": "sample changeSummary"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `changeSummary` | `String` | No | None | Field constraint defined in DTO |

---

### 26. `POST {{ _.baseUrl }}/api/v1/admin/navigation`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsNavigationAdminController.createNavItem`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CmsNavigationItem`

```json
{
  "id": {},
  "label": "sample label",
  "destination": "sample destination",
  "itemType": "sample itemType",
  "displayOrder": 1,
  "isVisible": true,
  "openInNewTab": true,
  "requiresAuth": true,
  "parentId": {},
  "createdAt": "2026-11-05T00:00:00Z",
  "updatedAt": "2026-11-05T00:00:00Z"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id, @GeneratedValue(strategy = GenerationType.UUID) | Field constraint defined in DTO |
| `label` | `String` | No | @Column(nullable = false, length = 100) | Field constraint defined in DTO |
| `destination` | `String` | No | @Column(nullable = false, length = 255) | Field constraint defined in DTO |
| `itemType` | `String` | No | None | Field constraint defined in DTO |
| `displayOrder` | `Integer` | No | None | Field constraint defined in DTO |
| `isVisible` | `Boolean` | No | None | Field constraint defined in DTO |
| `openInNewTab` | `Boolean` | No | None | Field constraint defined in DTO |
| `requiresAuth` | `Boolean` | No | None | Field constraint defined in DTO |
| `parentId` | `UUID` | No | @Column(name = "parent_id") | Field constraint defined in DTO |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Field constraint defined in DTO |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Field constraint defined in DTO |

---

### 27. `PATCH {{ _.baseUrl }}/api/v1/admin/navigation/reorder`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsNavigationAdminController.reorderNavItems`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ReorderRequest`

```json
{
  "order": []
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `order` | `List<Object>` | No | None | Field constraint defined in DTO |

---

### 28. `POST {{ _.baseUrl }}/api/v1/admin/landing-page/sections`

- **Microservice:** `admin-service`
- **Controller Method:** `CmsSectionAdminController.createSection`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CmsSection`

```json
{
  "id": {},
  "pageKey": "sample pageKey",
  "sectionKey": "sample sectionKey",
  "sectionType": "sample sectionType",
  "title": "Sample Title",
  "contentJson": "sample contentJson",
  "displayOrder": 1,
  "isVisible": true,
  "createdAt": "2026-11-05T00:00:00Z",
  "updatedAt": "2026-11-05T00:00:00Z"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id, @GeneratedValue(strategy = GenerationType.UUID) | Field constraint defined in DTO |
| `pageKey` | `String` | No | None | Field constraint defined in DTO |
| `sectionKey` | `String` | No | @Column(name = "section_key", nullable = false, length = 50) | Field constraint defined in DTO |
| `sectionType` | `String` | No | @Column(name = "section_type", nullable = false, length = 50) | Field constraint defined in DTO |
| `title` | `String` | No | @Column(length = 200) | Field constraint defined in DTO |
| `contentJson` | `String` | No | @Column(name = "content_json", columnDefinition = "TEXT", nullable = false) | Field constraint defined in DTO |
| `displayOrder` | `Integer` | No | None | Field constraint defined in DTO |
| `isVisible` | `Boolean` | No | None | Field constraint defined in DTO |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Field constraint defined in DTO |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Field constraint defined in DTO |

---

### 29. `POST {{ _.baseUrl }}/api/v1/cart`

- **Microservice:** `cart-service`
- **Controller Method:** `CartController.addToCart`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CartRequest`

```json
{
  "courseId": 1,
  "instructorId": "sample-uuid-1234",
  "courseName": "sample courseName",
  "price": 99.99
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `instructorId` | `String` | **YES** | @NotBlank(message = "Instructor ID is required") | Field constraint defined in DTO |
| `courseName` | `String` | No | None | Field constraint defined in DTO |
| `price` | `Double` | No | None | Field constraint defined in DTO |

---

### 30. `PUT {{ _.baseUrl }}/api/v1/cart/coupon`

- **Microservice:** `cart-service`
- **Controller Method:** `CartController.applyCoupon`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CouponRequest`

```json
{
  "couponCode": "WELCOME25"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Field constraint defined in DTO |

---

### 31. `POST {{ _.baseUrl }}/api/v1/cart/internal/add`

- **Microservice:** `cart-service`
- **Controller Method:** `CartController.addToCartInternal`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `com.lms.cart_service.dto.CartRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 32. `POST {{ _.baseUrl }}/api/v1/coupons`

- **Microservice:** `coupon-service`
- **Controller Method:** `CouponController.create`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CouponCreateRequest`

```json
{
  "code": "IN",
  "title": "Sample Title",
  "description": "Detailed description text.",
  "discountType": "sample discountType",
  "discountValue": 10.5,
  "minimumOrderAmount": 99.99,
  "maximumDiscountAmount": 99.99,
  "usageLimit": 1,
  "usageLimitPerUser": 1,
  "validFrom": "2026-11-05T00:00:00Z",
  "validUntil": "2026-11-05T00:00:00Z",
  "applicableTo": "sample applicableTo",
  "applicableCourseIds": [
    "item1",
    "item2"
  ],
  "stackable": true,
  "status": "ACTIVE"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `code` | `String` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | None | Field constraint defined in DTO |
| `discountType` | `String` | No | None | Field constraint defined in DTO |
| `discountValue` | `Double` | No | None | Field constraint defined in DTO |
| `minimumOrderAmount` | `Double` | No | None | Field constraint defined in DTO |
| `maximumDiscountAmount` | `Double` | No | None | Field constraint defined in DTO |
| `usageLimit` | `Integer` | No | None | Field constraint defined in DTO |
| `usageLimitPerUser` | `Integer` | No | None | Field constraint defined in DTO |
| `validFrom` | `Instant` | No | None | Field constraint defined in DTO |
| `validUntil` | `Instant` | No | None | Field constraint defined in DTO |
| `applicableTo` | `String` | No | None | Field constraint defined in DTO |
| `applicableCourseIds` | `List<String>` | No | None | Field constraint defined in DTO |
| `stackable` | `Boolean` | No | None | Field constraint defined in DTO |
| `status` | `String` | No | None | Field constraint defined in DTO |

---

### 33. `POST {{ _.baseUrl }}/api/v1/coupons/bulk`

- **Microservice:** `coupon-service`
- **Controller Method:** `CouponController.bulk`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BulkRequest`

```json
{
  "campaignName": "sample campaignName",
  "discountType": "sample discountType",
  "discountValue": 10.5,
  "totalCoupons": 1,
  "startTime": "2026-11-05T00:00:00Z",
  "expiryDate": "2026-11-05T00:00:00Z",
  "creatorRole": "sample creatorRole",
  "courseId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `campaignName` | `String` | No | None | Field constraint defined in DTO |
| `discountType` | `String` | No | None | Field constraint defined in DTO |
| `discountValue` | `Double` | No | None | Field constraint defined in DTO |
| `totalCoupons` | `Integer` | No | None | Field constraint defined in DTO |
| `startTime` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `expiryDate` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `creatorRole` | `String` | No | None | Field constraint defined in DTO |
| `courseId` | `String` | No | None | Field constraint defined in DTO |

---

### 34. `POST {{ _.baseUrl }}/api/v1/coupons/validate`

- **Microservice:** `coupon-service`
- **Controller Method:** `CouponController.validate`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ValidateRequest`

```json
{
  "couponCode": "WELCOME25",
  "courseId": 1,
  "price": 99.99
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `price` | `Double` | No | None | Field constraint defined in DTO |

---

### 35. `POST {{ _.baseUrl }}/api/v1/coupons/best-discount`

- **Microservice:** `coupon-service`
- **Controller Method:** `CouponController.bestDiscount`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AutoApplyRequest`

```json
{
  "courseId": "sample-uuid-1234",
  "price": 99.99
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Field constraint defined in DTO |
| `price` | `Double` | No | None | Field constraint defined in DTO |

---

### 36. `POST {{ _.baseUrl }}/api/v1/coupons/redeem`

- **Microservice:** `coupon-service`
- **Controller Method:** `CouponController.redeem`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `RedeemRequest`

```json
{
  "couponCode": "WELCOME25",
  "courseId": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |

---

### 37. `POST {{ _.baseUrl }}/api/v1/assignments`

- **Microservice:** `course-service`
- **Controller Method:** `AssignmentController.createAssignment`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AssignmentRequest`

```json
{
  "courseId": 1,
  "sectionId": 1,
  "title": "Sample Title",
  "description": "Detailed description text.",
  "instructions": "sample instructions",
  "maxScore": 1,
  "dueDate": "2026-11-05T00:00:00Z",
  "allowedFileTypes": "sample allowedFileTypes",
  "maxFileSizeBytes": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `sectionId` | `Long` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | None | Field constraint defined in DTO |
| `instructions` | `String` | No | None | Field constraint defined in DTO |
| `maxScore` | `Integer` | No | None | Field constraint defined in DTO |
| `dueDate` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `allowedFileTypes` | `String` | No | None | Field constraint defined in DTO |
| `maxFileSizeBytes` | `Long` | No | None | Field constraint defined in DTO |

---

### 38. `POST {{ _.baseUrl }}/api/v1/assignments/{assignmentId}/submission`

- **Microservice:** `course-service`
- **Controller Method:** `AssignmentController.createOrUpdateSubmission`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `SubmissionRequest`

```json
{
  "submissionText": "sample submissionText",
  "fileUrl": "https://example.com/asset.png"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `submissionText` | `String` | No | None | Field constraint defined in DTO |
| `fileUrl` | `String` | No | None | Field constraint defined in DTO |

---

### 39. `PATCH {{ _.baseUrl }}/api/v1/assignments/submissions/{submissionId}/grade`

- **Microservice:** `course-service`
- **Controller Method:** `AssignmentController.gradeSubmission`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `GradingRequest`

```json
{
  "score": 1,
  "feedback": "sample feedback"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `score` | `Integer` | No | None | Field constraint defined in DTO |
| `feedback` | `String` | No | None | Field constraint defined in DTO |

---

### 40. `POST {{ _.baseUrl }}/api/v1/admin/banners`

- **Microservice:** `course-service`
- **Controller Method:** `BannerController.createBanner`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BannerCreateRequest`

```json
{
  "title": "Sample Title",
  "description": "Detailed description text.",
  "imageUrl": "https://example.com/asset.png",
  "mobileImageUrl": "9876543210",
  "altText": "sample altText",
  "ctaText": "sample ctaText",
  "ctaUrl": "https://example.com/asset.png",
  "courseId": 1,
  "displayOrder": 1,
  "status": {},
  "targetType": {},
  "startDate": "2026-11-05T00:00:00Z",
  "endDate": "2026-11-05T00:00:00Z",
  "overlayType": "sample overlayType",
  "overlayColor": "sample overlayColor",
  "overlayOpacity": 1,
  "gradientDirection": "sample gradientDirection",
  "headingColor": "sample headingColor",
  "descriptionColor": "Detailed description text.",
  "textShadowEnabled": true,
  "contentAlignment": "sample contentAlignment",
  "verticalAlignment": "sample verticalAlignment"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required"), @Size(max = 200, message = "Title must not exceed 200 characters") | Field constraint defined in DTO |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required"), @Size(max = 2000, message = "Description must not exceed 2000 characters") | Field constraint defined in DTO |
| `imageUrl` | `String` | No | None | Field constraint defined in DTO |
| `mobileImageUrl` | `String` | No | None | Field constraint defined in DTO |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Field constraint defined in DTO |
| `ctaText` | `String` | **YES** | @NotBlank(message = "CTA text is required"), @Size(max = 100, message = "CTA text must not exceed 100 characters") | Field constraint defined in DTO |
| `ctaUrl` | `String` | **YES** | @NotBlank(message = "CTA URL is required"), @Size(max = 500, message = "CTA URL must not exceed 500 characters") | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required"), @Min(value = 1, message = "Display order must be at least 1") | Field constraint defined in DTO |
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Field constraint defined in DTO |
| `targetType` | `BannerTargetType` | No | None | Field constraint defined in DTO |
| `startDate` | `Instant` | No | None | Field constraint defined in DTO |
| `endDate` | `Instant` | No | None | Field constraint defined in DTO |
| `overlayType` | `String` | No | None | Field constraint defined in DTO |
| `overlayColor` | `String` | No | None | Field constraint defined in DTO |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90"), @Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Field constraint defined in DTO |
| `gradientDirection` | `String` | No | None | Field constraint defined in DTO |
| `headingColor` | `String` | No | None | Field constraint defined in DTO |
| `descriptionColor` | `String` | No | None | Field constraint defined in DTO |
| `textShadowEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `contentAlignment` | `String` | No | None | Field constraint defined in DTO |
| `verticalAlignment` | `String` | No | None | Field constraint defined in DTO |

---

### 41. `PUT {{ _.baseUrl }}/api/v1/admin/banners/{id}`

- **Microservice:** `course-service`
- **Controller Method:** `BannerController.updateBanner`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BannerUpdateRequest`

```json
{
  "title": "Sample Title",
  "description": "Detailed description text.",
  "imageUrl": "https://example.com/asset.png",
  "mobileImageUrl": "9876543210",
  "altText": "sample altText",
  "ctaText": "sample ctaText",
  "ctaUrl": "https://example.com/asset.png",
  "courseId": 1,
  "displayOrder": 1,
  "status": {},
  "targetType": {},
  "startDate": "2026-11-05T00:00:00Z",
  "endDate": "2026-11-05T00:00:00Z",
  "overlayType": "sample overlayType",
  "overlayColor": "sample overlayColor",
  "overlayOpacity": 1,
  "gradientDirection": "sample gradientDirection",
  "headingColor": "sample headingColor",
  "descriptionColor": "Detailed description text.",
  "textShadowEnabled": true,
  "contentAlignment": "sample contentAlignment",
  "verticalAlignment": "sample verticalAlignment"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required"), @Size(max = 200, message = "Title must not exceed 200 characters") | Field constraint defined in DTO |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required"), @Size(max = 2000, message = "Description must not exceed 2000 characters") | Field constraint defined in DTO |
| `imageUrl` | `String` | No | None | Field constraint defined in DTO |
| `mobileImageUrl` | `String` | No | None | Field constraint defined in DTO |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Field constraint defined in DTO |
| `ctaText` | `String` | **YES** | @NotBlank(message = "CTA text is required"), @Size(max = 100, message = "CTA text must not exceed 100 characters") | Field constraint defined in DTO |
| `ctaUrl` | `String` | **YES** | @NotBlank(message = "CTA URL is required"), @Size(max = 500, message = "CTA URL must not exceed 500 characters") | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required"), @Min(value = 1, message = "Display order must be at least 1") | Field constraint defined in DTO |
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Field constraint defined in DTO |
| `targetType` | `BannerTargetType` | No | None | Field constraint defined in DTO |
| `startDate` | `Instant` | No | None | Field constraint defined in DTO |
| `endDate` | `Instant` | No | None | Field constraint defined in DTO |
| `overlayType` | `String` | No | None | Field constraint defined in DTO |
| `overlayColor` | `String` | No | None | Field constraint defined in DTO |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90"), @Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Field constraint defined in DTO |
| `gradientDirection` | `String` | No | None | Field constraint defined in DTO |
| `headingColor` | `String` | No | None | Field constraint defined in DTO |
| `descriptionColor` | `String` | No | None | Field constraint defined in DTO |
| `textShadowEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `contentAlignment` | `String` | No | None | Field constraint defined in DTO |
| `verticalAlignment` | `String` | No | None | Field constraint defined in DTO |

---

### 42. `PATCH {{ _.baseUrl }}/api/v1/admin/banners/{id}`

- **Microservice:** `course-service`
- **Controller Method:** `BannerController.partialUpdateBanner`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BannerPartialUpdateRequest`

```json
{
  "title": "Sample Title",
  "description": "Detailed description text.",
  "imageUrl": "https://example.com/asset.png",
  "mobileImageUrl": "9876543210",
  "altText": "sample altText",
  "ctaText": "sample ctaText",
  "ctaUrl": "https://example.com/asset.png",
  "courseId": 1,
  "displayOrder": 1,
  "status": {},
  "targetType": {},
  "startDate": "2026-11-05T00:00:00Z",
  "endDate": "2026-11-05T00:00:00Z",
  "overlayType": "sample overlayType",
  "overlayColor": "sample overlayColor",
  "overlayOpacity": 1,
  "gradientDirection": "sample gradientDirection",
  "headingColor": "sample headingColor",
  "descriptionColor": "Detailed description text.",
  "textShadowEnabled": true,
  "contentAlignment": "sample contentAlignment",
  "verticalAlignment": "sample verticalAlignment"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | No | @Size(max = 200, message = "Title must not exceed 200 characters") | Field constraint defined in DTO |
| `description` | `String` | No | @Size(max = 2000, message = "Description must not exceed 2000 characters") | Field constraint defined in DTO |
| `imageUrl` | `String` | No | None | Field constraint defined in DTO |
| `mobileImageUrl` | `String` | No | None | Field constraint defined in DTO |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Field constraint defined in DTO |
| `ctaText` | `String` | No | @Size(max = 100, message = "CTA text must not exceed 100 characters") | Field constraint defined in DTO |
| `ctaUrl` | `String` | No | @Size(max = 500, message = "CTA URL must not exceed 500 characters") | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `displayOrder` | `Integer` | No | @Min(value = 1, message = "Display order must be at least 1") | Field constraint defined in DTO |
| `status` | `BannerStatus` | No | None | Field constraint defined in DTO |
| `targetType` | `BannerTargetType` | No | None | Field constraint defined in DTO |
| `startDate` | `Instant` | No | None | Field constraint defined in DTO |
| `endDate` | `Instant` | No | None | Field constraint defined in DTO |
| `overlayType` | `String` | No | None | Field constraint defined in DTO |
| `overlayColor` | `String` | No | None | Field constraint defined in DTO |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90"), @Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Field constraint defined in DTO |
| `gradientDirection` | `String` | No | None | Field constraint defined in DTO |
| `headingColor` | `String` | No | None | Field constraint defined in DTO |
| `descriptionColor` | `String` | No | None | Field constraint defined in DTO |
| `textShadowEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `contentAlignment` | `String` | No | None | Field constraint defined in DTO |
| `verticalAlignment` | `String` | No | None | Field constraint defined in DTO |

---

### 43. `PATCH {{ _.baseUrl }}/api/v1/admin/banners/{id}/status`

- **Microservice:** `course-service`
- **Controller Method:** `BannerController.updateBannerStatus`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BannerStatusUpdateRequest`

```json
{
  "status": {}
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Field constraint defined in DTO |

---

### 44. `PATCH {{ _.baseUrl }}/api/v1/admin/banners/reorder`

- **Microservice:** `course-service`
- **Controller Method:** `BannerController.reorderBanners`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BannerReorderRequest`

```json
{
  "banners": [],
  "id": 1,
  "displayOrder": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `banners` | `List<BannerOrderItem>` | **YES** | @NotEmpty(message = "Banner list cannot be empty"), @Valid | Field constraint defined in DTO |
| `id` | `Long` | **YES** | @NotNull(message = "Banner ID is required") | Field constraint defined in DTO |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required") | Field constraint defined in DTO |

---

### 45. `PATCH {{ _.baseUrl }}/api/v1/certificates/admin/{certificateId}/revoke`

- **Microservice:** `course-service`
- **Controller Method:** `CertificateController.revokeCertificate`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `RevokeRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 46. `POST {{ _.baseUrl }}/api/v1/courses`

- **Microservice:** `course-service`
- **Controller Method:** `CourseController.createCourse`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseRequestDTO`

```json
{
  "title": "Sample Title",
  "subtitle": "Sample Title",
  "description": "Detailed description text.",
  "category": "sample category",
  "level": "sample level",
  "language": "sample language",
  "price": 99.99,
  "thumbnail": "sample thumbnail",
  "instructorId": {},
  "status": "ACTIVE",
  "premium": true
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required"), @Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters") | Field constraint defined in DTO |
| `subtitle` | `String` | No | @Size(max = 200, message = "Subtitle must not exceed 200 characters") | Field constraint defined in DTO |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required"), @Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters") | Field constraint defined in DTO |
| `category` | `String` | **YES** | @NotBlank(message = "Category is required"), @Size(max = 50, message = "Category must not exceed 50 characters") | Field constraint defined in DTO |
| `level` | `String` | No | @Size(max = 50, message = "Level must not exceed 50 characters") | Field constraint defined in DTO |
| `language` | `String` | No | @Size(max = 50, message = "Language must not exceed 50 characters") | Field constraint defined in DTO |
| `price` | `BigDecimal` | **YES** | @NotNull(message = "Price is required"), @DecimalMin(value = "0.0", message = "Price must be at least 0.0") | Field constraint defined in DTO |
| `thumbnail` | `String` | No | None | Field constraint defined in DTO |
| `instructorId` | `UUID` | **YES** | @NotNull(message = "Instructor ID is required") | Field constraint defined in DTO |
| `status` | `String` | No | @Pattern(regexp = "DRAFT|PUBLISHED|ARCHIVED", message = "Status must be DRAFT, PUBLISHED, or ARCHIVED") | Field constraint defined in DTO |
| `premium` | `Boolean` | No | None | Field constraint defined in DTO |

---

### 47. `PUT {{ _.baseUrl }}/api/v1/courses/{id}`

- **Microservice:** `course-service`
- **Controller Method:** `CourseController.updateCourse`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `Course`

```json
{
  "id": 1,
  "title": "Sample Title",
  "subtitle": "Sample Title",
  "description": "Detailed description text.",
  "category": "sample category",
  "level": "sample level",
  "language": "sample language",
  "price": 99.99,
  "thumbnail": "sample thumbnail",
  "instructorId": {},
  "instructorName": "sample instructorName",
  "status": "ACTIVE",
  "isPublished": true,
  "premium": true,
  "searchCount": 1,
  "viewCount": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | @Id, @GeneratedValue(strategy = GenerationType.IDENTITY) | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `subtitle` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | @Column(length = 2000) | Field constraint defined in DTO |
| `category` | `String` | No | None | Field constraint defined in DTO |
| `level` | `String` | No | None | Field constraint defined in DTO |
| `language` | `String` | No | None | Field constraint defined in DTO |
| `price` | `BigDecimal` | No | None | Field constraint defined in DTO |
| `thumbnail` | `String` | No | None | Field constraint defined in DTO |
| `instructorId` | `UUID` | No | None | Field constraint defined in DTO |
| `instructorName` | `String` | No | None | Field constraint defined in DTO |
| `status` | `String` | No | None | Field constraint defined in DTO |
| `isPublished` | `Boolean` | No | @Column(insertable = false, updatable = false) | Field constraint defined in DTO |
| `premium` | `Boolean` | No | None | Field constraint defined in DTO |
| `searchCount` | `Long` | No | None | Field constraint defined in DTO |
| `viewCount` | `Long` | No | None | Field constraint defined in DTO |

---

### 48. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/faqs`

- **Microservice:** `course-service`
- **Controller Method:** `CourseFAQController.createFAQ`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseFAQDTO`

```json
{
  "id": 1,
  "courseId": 1,
  "question": "sample question",
  "answer": "sample answer",
  "displayOrder": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `question` | `String` | **YES** | @NotBlank(message = "Question is required") | Field constraint defined in DTO |
| `answer` | `String` | **YES** | @NotBlank(message = "Answer is required") | Field constraint defined in DTO |
| `displayOrder` | `Integer` | No | None | Field constraint defined in DTO |

---

### 49. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/materials`

- **Microservice:** `course-service`
- **Controller Method:** `CourseMaterialsController.createMaterial`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseMaterialsDTO`

```json
{
  "id": 1,
  "courseId": 1,
  "materialName": "sample materialName",
  "materialType": "sample materialType",
  "fileUrl": "https://example.com/asset.png",
  "fileSize": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `materialName` | `String` | **YES** | @NotBlank(message = "Material name is required"), @Size(max = 255, message = "Material name must not exceed 255 characters") | Field constraint defined in DTO |
| `materialType` | `String` | **YES** | @NotBlank(message = "Material type is required"), @Size(max = 50, message = "Material type must not exceed 50 characters") | Field constraint defined in DTO |
| `fileUrl` | `String` | **YES** | @NotBlank(message = "File URL is required") | Field constraint defined in DTO |
| `fileSize` | `Long` | No | None | Field constraint defined in DTO |

---

### 50. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/preview`

- **Microservice:** `course-service`
- **Controller Method:** `CoursePreviewController.createPreview`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CoursePreview`

```json
{
  "id": 1,
  "title": "Sample Title",
  "videoUrl": "sample-uuid-1234",
  "duration": 1,
  "course": {
    "id": 1,
    "title": "Sample Title",
    "subtitle": "Sample Title",
    "description": "Detailed description text.",
    "category": "sample category",
    "level": "sample level",
    "language": "sample language",
    "price": 99.99,
    "thumbnail": "sample thumbnail",
    "instructorId": {},
    "instructorName": "sample instructorName",
    "status": "ACTIVE",
    "isPublished": true,
    "premium": true,
    "searchCount": 1,
    "viewCount": 1
  }
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | @Id, @GeneratedValue(strategy = GenerationType.IDENTITY) | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `videoUrl` | `String` | No | None | Field constraint defined in DTO |
| `duration` | `Integer` | No | None | Field constraint defined in DTO |
| `course` | `Course` | No | @ManyToOne, @JoinColumn(name = "course_id") | Field constraint defined in DTO |

---

### 51. `PATCH {{ _.baseUrl }}/api/v1/courses/{courseId}/preview`

- **Microservice:** `course-service`
- **Controller Method:** `CoursePreviewController.updatePreview`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdatePreviewRequest`

```json
{
  "title": "Sample Title",
  "videoUrl": "sample-uuid-1234",
  "duration": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | No | None | Field constraint defined in DTO |
| `videoUrl` | `String` | No | None | Field constraint defined in DTO |
| `duration` | `Integer` | No | None | Field constraint defined in DTO |

---

### 52. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/requirements`

- **Microservice:** `course-service`
- **Controller Method:** `CourseRequirementsController.createRequirement`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseRequirementsDTO`

```json
{
  "id": 1,
  "courseId": 1,
  "requirementType": "sample requirementType",
  "requirementText": "sample requirementText"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `requirementType` | `String` | **YES** | @NotBlank(message = "Requirement type is required"), @Size(max = 50, message = "Requirement type must not exceed 50 characters") | Field constraint defined in DTO |
| `requirementText` | `String` | **YES** | @NotBlank(message = "Requirement text is required") | Field constraint defined in DTO |

---

### 53. `POST {{ _.baseUrl }}/api/v1/enrollments/internal/enroll`

- **Microservice:** `course-service`
- **Controller Method:** `EnrollmentController.enrollStudentInternal`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `EnrollmentRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 54. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/outcomes`

- **Microservice:** `course-service`
- **Controller Method:** `LearningOutcomesController.createOutcome`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LearningOutcomesDTO`

```json
{
  "id": 1,
  "courseId": 1,
  "outcomeText": "sample outcomeText",
  "skillCategory": "sample skillCategory"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | None | Field constraint defined in DTO |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `outcomeText` | `String` | **YES** | @NotBlank(message = "Outcome text is required") | Field constraint defined in DTO |
| `skillCategory` | `String` | No | @Size(max = 50, message = "Skill category must not exceed 50 characters") | Field constraint defined in DTO |

---

### 55. `POST {{ _.baseUrl }}/api/v1/sections/{sectionId}/lectures`

- **Microservice:** `course-service`
- **Controller Method:** `LectureController.createLecture`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `Lecture`

```json
{
  "id": 1,
  "title": "Sample Title",
  "description": "Detailed description text.",
  "videoUrl": "sample-uuid-1234",
  "duration": 1,
  "orderIndex": 1,
  "previewEnabled": true,
  "resources": "sample resources",
  "type": "VIDEO",
  "section": {
    "id": 1,
    "title": "Sample Title",
    "orderIndex": 1,
    "course": {},
    "lectures": []
  }
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | @Id, @GeneratedValue(strategy = GenerationType.IDENTITY) | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | None | Field constraint defined in DTO |
| `videoUrl` | `String` | No | None | Field constraint defined in DTO |
| `duration` | `Integer` | No | None | Field constraint defined in DTO |
| `orderIndex` | `Integer` | No | None | Field constraint defined in DTO |
| `previewEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `resources` | `String` | No | None | Field constraint defined in DTO |
| `type` | `LectureType` | No | None | Field constraint defined in DTO |
| `section` | `Section` | No | @ManyToOne, @JoinColumn(name = "section_id"), @JsonIgnore | Field constraint defined in DTO |

---

### 56. `POST {{ _.baseUrl }}/api/v1/live-classes`

- **Microservice:** `course-service`
- **Controller Method:** `LiveClassController.createLiveClass`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LiveClassRequest`

```json
{
  "courseId": 1,
  "sectionId": 1,
  "title": "Sample Title",
  "description": "Detailed description text.",
  "meetingUrl": "https://example.com/asset.png",
  "meetingProvider": "sample-uuid-1234",
  "scheduledStartTime": "2026-11-05T00:00:00Z",
  "scheduledEndTime": "2026-11-05T00:00:00Z",
  "maxParticipants": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `sectionId` | `Long` | No | None | Field constraint defined in DTO |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required"), @Size(max = 255, message = "Title must not exceed 255 characters") | Field constraint defined in DTO |
| `description` | `String` | No | @Size(max = 2000, message = "Description must not exceed 2000 characters") | Field constraint defined in DTO |
| `meetingUrl` | `String` | No | None | Field constraint defined in DTO |
| `meetingProvider` | `String` | **YES** | @NotNull(message = "Meeting provider is required") | Field constraint defined in DTO |
| `scheduledStartTime` | `LocalDateTime` | **YES** | @NotNull(message = "Scheduled start time is required") | Field constraint defined in DTO |
| `scheduledEndTime` | `LocalDateTime` | **YES** | @NotNull(message = "Scheduled end time is required") | Field constraint defined in DTO |
| `maxParticipants` | `Integer` | No | @Positive(message = "Max participants must be positive") | Field constraint defined in DTO |

---

### 57. `PATCH {{ _.baseUrl }}/api/v1/live-classes/{liveClassId}/complete`

- **Microservice:** `course-service`
- **Controller Method:** `LiveClassController.completeLiveClass`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LiveClassCompleteRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 58. `PATCH {{ _.baseUrl }}/api/v1/progress/lectures/{lectureId}`

- **Microservice:** `course-service`
- **Controller Method:** `ProgressController.updateProgress`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LectureProgressRequest`

```json
{
  "progressPercentage": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `progressPercentage` | `Integer` | No | None | Field constraint defined in DTO |

---

### 59. `POST {{ _.baseUrl }}/api/v1/quizzes/{quizId}/attempts/{attemptId}/answers`

- **Microservice:** `course-service`
- **Controller Method:** `QuizAttemptController.submitAnswer`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AnswerRequest`

```json
{
  "questionId": 1,
  "selectedOptionIds": [
    1,
    2
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `questionId` | `Long` | No | None | Field constraint defined in DTO |
| `selectedOptionIds` | `List<Long>` | No | None | Field constraint defined in DTO |

---

### 60. `POST {{ _.baseUrl }}/api/v1/quizzes`

- **Microservice:** `course-service`
- **Controller Method:** `QuizController.createQuiz`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `QuizRequest`

```json
{
  "courseId": 1,
  "sectionId": 1,
  "title": "Sample Title",
  "description": "Detailed description text.",
  "instructions": "sample instructions",
  "timeLimitMinutes": 1,
  "maxAttempts": 1,
  "passingScore": 1
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `sectionId` | `Long` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `description` | `String` | No | None | Field constraint defined in DTO |
| `instructions` | `String` | No | None | Field constraint defined in DTO |
| `timeLimitMinutes` | `Integer` | No | None | Field constraint defined in DTO |
| `maxAttempts` | `Integer` | No | None | Field constraint defined in DTO |
| `passingScore` | `Integer` | No | None | Field constraint defined in DTO |

---

### 61. `POST {{ _.baseUrl }}/api/v1/quizzes/{quizId}/questions`

- **Microservice:** `course-service`
- **Controller Method:** `QuizController.addQuestion`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `QuestionRequest`

```json
{
  "questionText": "sample questionText",
  "questionType": "sample questionType",
  "marks": 1,
  "orderIndex": 1,
  "explanation": "sample explanation",
  "options": []
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `questionText` | `String` | No | None | Field constraint defined in DTO |
| `questionType` | `String` | No | None | Field constraint defined in DTO |
| `marks` | `Integer` | No | None | Field constraint defined in DTO |
| `orderIndex` | `Integer` | No | None | Field constraint defined in DTO |
| `explanation` | `String` | No | None | Field constraint defined in DTO |
| `options` | `List<OptionRequest>` | No | None | Field constraint defined in DTO |

---

### 62. `POST {{ _.baseUrl }}/api/v1/courses/{courseId}/sections`

- **Microservice:** `course-service`
- **Controller Method:** `SectionController.createSection`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `Section`

```json
{
  "id": 1,
  "title": "Sample Title",
  "orderIndex": 1,
  "course": {
    "id": 1,
    "title": "Sample Title",
    "subtitle": "Sample Title",
    "description": "Detailed description text.",
    "category": "sample category",
    "level": "sample level",
    "language": "sample language",
    "price": 99.99,
    "thumbnail": "sample thumbnail",
    "instructorId": {},
    "instructorName": "sample instructorName",
    "status": "ACTIVE",
    "isPublished": true,
    "premium": true,
    "searchCount": 1,
    "viewCount": 1
  },
  "lectures": []
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `id` | `Long` | No | @Id, @GeneratedValue(strategy = GenerationType.IDENTITY) | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `orderIndex` | `Integer` | No | None | Field constraint defined in DTO |
| `course` | `Course` | No | @ManyToOne, @JoinColumn(name = "course_id"), @JsonIgnore | Field constraint defined in DTO |
| `lectures` | `List<Lecture>` | No | None | Field constraint defined in DTO |

---

### 63. `POST {{ _.baseUrl }}/api/v1/instructors/{id}/courses/{courseId}/announcements`

- **Microservice:** `instructor-service`
- **Controller Method:** `AnnouncementController.createAnnouncement`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AnnouncementRequest`

```json
{
  "title": "Sample Title",
  "message": "sample message"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |

---

### 64. `POST {{ _.baseUrl }}/api/v1/instructors/{id}/courses/{courseId}/grades`

- **Microservice:** `instructor-service`
- **Controller Method:** `CourseController.assignOrUpdateGrade`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `GradeRequestDTO`

```json
{
  "studentId": "sample-uuid-1234",
  "grade": {}
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `studentId` | `String` | No | None | Field constraint defined in DTO |
| `grade` | `Object` | No | None | Field constraint defined in DTO |

---

### 65. `POST {{ _.baseUrl }}/api/v1/instructors/{id}/courses/{courseId}/messages`

- **Microservice:** `instructor-service`
- **Controller Method:** `CourseMessageController.sendMessage`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseMessageRequest`

```json
{
  "subject": "sample subject",
  "message": "sample message"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `subject` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |

---

### 66. `POST {{ _.baseUrl }}/api/v1/instructors/{instructorId}/courses/{courseId}/modules`

- **Microservice:** `instructor-service`
- **Controller Method:** `ModuleController.addModule`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ModuleRequest`

```json
{
  "title": "Sample Title",
  "description": "Detailed description text."
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Module title is required"), @Size(max = 255, message = "Module title must be at most 255 characters") | Field constraint defined in DTO |
| `description` | `String` | **YES** | @NotBlank(message = "Module description is required"), @Size(max = 2000, message = "Module description must be at most 2000 characters") | Field constraint defined in DTO |

---

### 67. `POST {{ _.baseUrl }}/api/v1/admin/broadcast`

- **Microservice:** `notification-service`
- **Controller Method:** `AdminNotificationController.broadcast`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BroadcastRequest`

```json
{
  "userIds": [
    "item1",
    "item2"
  ],
  "templateName": "sample templateName",
  "variables": {
    "key": "value"
  },
  "title": "Sample Title",
  "message": "sample message",
  "channel": "sample channel"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `userIds` | `List<String>` | No | None | Field constraint defined in DTO |
| `templateName` | `String` | No | None | Field constraint defined in DTO |
| `variables` | `Map<String, String>` | No | None | Field constraint defined in DTO |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Field constraint defined in DTO |
| `message` | `String` | **YES** | @NotBlank(message = "Message is required") | Field constraint defined in DTO |
| `channel` | `String` | No | None | Field constraint defined in DTO |

---

### 68. `PUT {{ _.baseUrl }}/api/v1/admin/settings/notifications`

- **Microservice:** `notification-service`
- **Controller Method:** `AdminNotificationController.updateSettings`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `NotificationSettingsRequest`

```json
{
  "emailEnabled": true,
  "pushEnabled": true,
  "smsEnabled": true
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `emailEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `pushEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `smsEnabled` | `Boolean` | No | None | Field constraint defined in DTO |

---

### 69. `POST {{ _.baseUrl }}/api/v1/announcements`

- **Microservice:** `notification-service`
- **Controller Method:** `AnnouncementController.createAnnouncement`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CreateAnnouncementRequest`

```json
{
  "title": "Sample Title",
  "message": "sample message",
  "userIds": [],
  "scheduledAt": "2026-11-05T00:00:00Z",
  "sendToAll": true,
  "courseId": 1,
  "createdBy": {}
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank | Field constraint defined in DTO |
| `message` | `String` | **YES** | @NotBlank | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `scheduledAt` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | **YES** | @NotNull | Field constraint defined in DTO |
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `createdBy` | `UUID` | No | None | Field constraint defined in DTO |

---

### 70. `POST {{ _.baseUrl }}/api/v1/assignments/reminder`

- **Microservice:** `notification-service`
- **Controller Method:** `AssignmentReminderController.sendReminder`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `AssignmentReminderRequest`

```json
{
  "courseId": 1,
  "assignmentId": {},
  "instructorId": {},
  "title": "Sample Title",
  "message": "sample message",
  "dueDate": "2026-11-05T00:00:00Z",
  "sendToAll": true,
  "userIds": [],
  "channels": [
    "item1",
    "item2"
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `assignmentId` | `UUID` | No | None | Field constraint defined in DTO |
| `instructorId` | `UUID` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |
| `dueDate` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | No | None | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `channels` | `List<String>` | No | None | Field constraint defined in DTO |

---

### 71. `POST {{ _.baseUrl }}/api/v1/certificates/notify`

- **Microservice:** `notification-service`
- **Controller Method:** `CertificateNotifyController.notifyUsers`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CertificateNotifyRequest`

```json
{
  "courseId": 1,
  "certificateId": {},
  "instructorId": {},
  "title": "Sample Title",
  "message": "sample message",
  "issuedAt": "2026-11-05T00:00:00Z",
  "sendToAll": true,
  "userIds": [],
  "channels": [
    "item1",
    "item2"
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `certificateId` | `UUID` | No | None | Field constraint defined in DTO |
| `instructorId` | `UUID` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |
| `issuedAt` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | No | None | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `channels` | `List<String>` | No | None | Field constraint defined in DTO |

---

### 72. `POST {{ _.baseUrl }}/api/v1/notifications/course/{courseId}`

- **Microservice:** `notification-service`
- **Controller Method:** `CourseNotificationController.notifyCourse`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseNotificationRequest`

```json
{
  "title": "Sample Title",
  "message": "sample message",
  "sendToAll": true,
  "userIds": [],
  "channels": [
    "item1",
    "item2"
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | No | None | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `channels` | `List<String>` | No | None | Field constraint defined in DTO |

---

### 73. `POST {{ _.baseUrl }}/api/v1/device-tokens`

- **Microservice:** `notification-service`
- **Controller Method:** `DeviceTokenController.registerDeviceToken`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `DeviceTokenRequest`

```json
{
  "token": "sample token",
  "deviceType": "sample deviceType",
  "deviceId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `token` | `String` | **YES** | @NotBlank(message = "Device token is required"), @JsonAlias({"deviceToken", "fcmToken", "pushToken"}) | Field constraint defined in DTO |
| `deviceType` | `String` | No | None | Field constraint defined in DTO |
| `deviceId` | `String` | No | None | Field constraint defined in DTO |

---

### 74. `POST {{ _.baseUrl }}/api/v1/notifications/instructor/{instructorId}`

- **Microservice:** `notification-service`
- **Controller Method:** `InstructorNotificationController.notifyInstructor`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `InstructorNotificationRequest`

```json
{
  "title": "Sample Title",
  "message": "sample message",
  "sendToAll": true,
  "userIds": [],
  "channels": [
    "item1",
    "item2"
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | No | None | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `channels` | `List<String>` | No | None | Field constraint defined in DTO |

---

### 75. `POST {{ _.baseUrl }}/api/v1/live-class/reminder`

- **Microservice:** `notification-service`
- **Controller Method:** `LiveClassReminderController.sendReminder`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LiveClassReminderRequest`

```json
{
  "courseId": 1,
  "instructorId": {},
  "title": "Sample Title",
  "message": "sample message",
  "classStartTime": "2026-11-05T00:00:00Z",
  "sendToAll": true,
  "userIds": [],
  "channels": [
    "item1",
    "item2"
  ]
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Field constraint defined in DTO |
| `instructorId` | `UUID` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |
| `message` | `String` | No | None | Field constraint defined in DTO |
| `classStartTime` | `LocalDateTime` | No | None | Field constraint defined in DTO |
| `sendToAll` | `Boolean` | No | None | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | No | None | Field constraint defined in DTO |
| `channels` | `List<String>` | No | None | Field constraint defined in DTO |

---

### 76. `POST {{ _.baseUrl }}/api/v1/notifications`

- **Microservice:** `notification-service`
- **Controller Method:** `NotificationController.createNotification`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CreateNotificationRequest`

```json
{
  "title": "Sample Title",
  "message": "sample message",
  "userIds": [],
  "channels": [],
  "priority": "LOW"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank | Field constraint defined in DTO |
| `message` | `String` | **YES** | @NotBlank | Field constraint defined in DTO |
| `userIds` | `List<UUID>` | **YES** | @NotEmpty | Field constraint defined in DTO |
| `channels` | `List<ChannelType>` | **YES** | @NotEmpty | Field constraint defined in DTO |
| `priority` | `Priority` | No | None | Field constraint defined in DTO |

---

### 77. `POST {{ _.baseUrl }}/api/v1/notifications/bulk`

- **Microservice:** `notification-service`
- **Controller Method:** `NotificationController.createBulkNotifications`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `BulkNotificationRequest`

```json
{
  "notifications": []
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `notifications` | `List<CreateNotificationRequest>` | **YES** | @NotEmpty | Field constraint defined in DTO |

---

### 78. `PUT {{ _.baseUrl }}/api/v1/preferences`

- **Microservice:** `notification-service`
- **Controller Method:** `PreferenceController.updatePreferences`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdatePreferenceRequest`

```json
{
  "emailEnabled": true,
  "pushEnabled": true,
  "inAppEnabled": true
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `emailEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `pushEnabled` | `Boolean` | No | None | Field constraint defined in DTO |
| `inAppEnabled` | `Boolean` | No | None | Field constraint defined in DTO |

---

### 79. `POST {{ _.baseUrl }}/api/v1/push/send`

- **Microservice:** `notification-service`
- **Controller Method:** `PushNotificationController.sendToUsers`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PushNotificationRequest`

```json
{
  "title": "Sample Title",
  "body": "sample body",
  "topic": "sample topic",
  "userIds": [
    "item1",
    "item2"
  ],
  "data": {
    "key": "value"
  }
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Field constraint defined in DTO |
| `body` | `String` | **YES** | @NotBlank(message = "Body is required") | Field constraint defined in DTO |
| `topic` | `String` | No | None | Field constraint defined in DTO |
| `userIds` | `List<String>` | No | None | Field constraint defined in DTO |
| `data` | `Map<String, String>` | No | None | Field constraint defined in DTO |

---

### 80. `POST {{ _.baseUrl }}/api/v1/templates`

- **Microservice:** `notification-service`
- **Controller Method:** `TemplateController.createTemplate`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `TemplateRequest`

```json
{
  "name": "sample name",
  "title": "Sample Title",
  "content": "sample content",
  "channel": "sample channel"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `name` | `String` | **YES** | @NotBlank(message = "Template name is required") | Field constraint defined in DTO |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Field constraint defined in DTO |
| `content` | `String` | **YES** | @NotBlank(message = "Content is required") | Field constraint defined in DTO |
| `channel` | `String` | No | None | Field constraint defined in DTO |

---

### 81. `POST {{ _.baseUrl }}/api/v1/orders/create`

- **Microservice:** `order-service`
- **Controller Method:** `OrderController.createOrder`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CreateOrderRequest`

```json
{
  "userId": "sample-uuid-1234",
  "courseIds": [
    1,
    2
  ],
  "totalAmount": 99.99,
  "couponCode": "WELCOME25"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `userId` | `String` | No | None | Field constraint defined in DTO |
| `courseIds` | `List<Long>` | No | None | Field constraint defined in DTO |
| `totalAmount` | `Double` | No | None | Field constraint defined in DTO |
| `couponCode` | `String` | No | None | Field constraint defined in DTO |

---

### 82. `POST {{ _.baseUrl }}/api/v1/payments/create`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.createPayment`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PaymentRequest`

```json
{
  "courseId": "sample-uuid-1234",
  "firstName": "John",
  "email": "user@example.com",
  "phone": "9876543210",
  "payerUserId": "sample-uuid-1234",
  "currency": "sample currency",
  "amount": 99.99,
  "productInfo": "sample productInfo",
  "instructorId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Field constraint defined in DTO |
| `firstName` | `String` | No | None | Field constraint defined in DTO |
| `email` | `String` | No | None | Field constraint defined in DTO |
| `phone` | `String` | No | None | Field constraint defined in DTO |
| `payerUserId` | `String` | No | None | Field constraint defined in DTO |
| `currency` | `String` | No | None | Field constraint defined in DTO |
| `amount` | `Double` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Field constraint defined in DTO |
| `productInfo` | `String` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Field constraint defined in DTO |
| `instructorId` | `String` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Field constraint defined in DTO |

---

### 83. `POST {{ _.baseUrl }}/api/v1/payments/callback/success`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.successCallbackJson`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PaymentCallbackRequest`

```json
{
  "status": "ACTIVE",
  "txnid": "sample-uuid-1234",
  "amount": "sample amount",
  "productinfo": "sample productinfo",
  "firstname": "John",
  "email": "user@example.com",
  "hash": "sample hash",
  "mihpayid": "sample-uuid-1234",
  "key": "sample key",
  "additionalCharges": "sample additionalCharges"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `status` | `String` | No | None | Field constraint defined in DTO |
| `txnid` | `String` | No | None | Field constraint defined in DTO |
| `amount` | `String` | No | None | Field constraint defined in DTO |
| `productinfo` | `String` | No | None | Field constraint defined in DTO |
| `firstname` | `String` | No | None | Field constraint defined in DTO |
| `email` | `String` | No | None | Field constraint defined in DTO |
| `hash` | `String` | No | None | Field constraint defined in DTO |
| `mihpayid` | `String` | No | None | Field constraint defined in DTO |
| `key` | `String` | No | None | Field constraint defined in DTO |
| `additionalCharges` | `String` | No | None | Field constraint defined in DTO |

---

### 84. `POST {{ _.baseUrl }}/api/v1/payments/verify`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.verifyPayment`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PaymentVerifyRequest`

```json
{
  "txnId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `txnId` | `String` | No | None | Field constraint defined in DTO |

---

### 85. `POST {{ _.baseUrl }}/api/v1/payments/payu/payment-links`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.createPaymentLink`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PaymentLinkCreateRequest`

```json
{
  "merchantId": "sample-uuid-1234",
  "accessToken": "sample accessToken",
  "payload": {
    "subAmount": 99.99,
    "isPartialPaymentAllowed": true,
    "description": "Detailed description text.",
    "source": "sample source"
  }
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `merchantId` | `String` | No | None | Field constraint defined in DTO |
| `accessToken` | `String` | No | None | Field constraint defined in DTO |
| `payload` | `PaymentLinkRequest` | No | None | Field constraint defined in DTO |

---

### 86. `POST {{ _.baseUrl }}/api/v1/payments/payu/consent-checkout`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.payuConsentCheckout`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PayUConsentCheckoutRequest`

```json
{
  "key": "sample key",
  "txnid": "sample-uuid-1234",
  "amount": "sample amount",
  "productinfo": "sample productinfo",
  "firstname": "John",
  "lastname": "Doe",
  "email": "user@example.com",
  "phone": "9876543210",
  "surl": "https://example.com/asset.png",
  "furl": "https://example.com/asset.png",
  "address1": "sample address1",
  "address2": "sample address2",
  "city": "sample city",
  "state": "sample state",
  "country": "sample country",
  "zipcode": "IN",
  "udf1": "sample udf1",
  "udf2": "sample udf2",
  "udf3": "sample udf3",
  "udf4": "sample udf4",
  "udf5": "sample udf5",
  "api_version": "sample api_version",
  "si": "sample si",
  "si_details": "sample si_details"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `key` | `String` | No | None | Field constraint defined in DTO |
| `txnid` | `String` | No | None | Field constraint defined in DTO |
| `amount` | `String` | No | None | Field constraint defined in DTO |
| `productinfo` | `String` | No | None | Field constraint defined in DTO |
| `firstname` | `String` | No | None | Field constraint defined in DTO |
| `lastname` | `String` | No | None | Field constraint defined in DTO |
| `email` | `String` | No | None | Field constraint defined in DTO |
| `phone` | `String` | No | None | Field constraint defined in DTO |
| `surl` | `String` | No | None | Field constraint defined in DTO |
| `furl` | `String` | No | None | Field constraint defined in DTO |
| `address1` | `String` | No | None | Field constraint defined in DTO |
| `address2` | `String` | No | None | Field constraint defined in DTO |
| `city` | `String` | No | None | Field constraint defined in DTO |
| `state` | `String` | No | None | Field constraint defined in DTO |
| `country` | `String` | No | None | Field constraint defined in DTO |
| `zipcode` | `String` | No | None | Field constraint defined in DTO |
| `udf1` | `String` | No | None | Field constraint defined in DTO |
| `udf2` | `String` | No | None | Field constraint defined in DTO |
| `udf3` | `String` | No | None | Field constraint defined in DTO |
| `udf4` | `String` | No | None | Field constraint defined in DTO |
| `udf5` | `String` | No | None | Field constraint defined in DTO |
| `api_version` | `String` | No | None | Field constraint defined in DTO |
| `si` | `String` | No | None | Field constraint defined in DTO |
| `si_details` | `String` | No | None | Field constraint defined in DTO |

---

### 87. `POST {{ _.baseUrl }}/api/v1/payments/refund`

- **Microservice:** `payment-service`
- **Controller Method:** `PaymentController.initiateRefund`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `RefundRequest`

```json
{
  "txnId": "sample-uuid-1234",
  "refundRequestId": "sample-uuid-1234",
  "amount": 99.99,
  "currency": "sample currency",
  "reason": "sample reason"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `txnId` | `String` | No | None | Field constraint defined in DTO |
| `refundRequestId` | `String` | No | None | Field constraint defined in DTO |
| `amount` | `Double` | No | None | Field constraint defined in DTO |
| `currency` | `String` | No | None | Field constraint defined in DTO |
| `reason` | `String` | No | None | Field constraint defined in DTO |

---

### 88. `POST {{ _.baseUrl }}/test/courses`

- **Microservice:** `payment-service`
- **Controller Method:** `TestCourseController.createCourse`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CourseCreateRequest`

```json
{
  "courseId": "sample-uuid-1234",
  "instructorName": "sample instructorName",
  "amount": 99.99,
  "title": "Sample Title"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Field constraint defined in DTO |
| `instructorName` | `String` | No | None | Field constraint defined in DTO |
| `amount` | `Double` | No | None | Field constraint defined in DTO |
| `title` | `String` | No | None | Field constraint defined in DTO |

---

### 89. `POST {{ _.baseUrl }}/api/v1/reviews`

- **Microservice:** `review-service`
- **Controller Method:** `ReviewController.createReview`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `CreateReviewRequest`

```json
{
  "courseId": 1,
  "rating": 1,
  "comment": "sample comment"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `rating` | `Integer` | **YES** | @NotNull(message = "Rating is required"), @Min(value = 1, message = "Rating must be at least 1"), @Max(value = 5, message = "Rating must be at most 5") | Field constraint defined in DTO |
| `comment` | `String` | No | @Size(max = 2000, message = "Comment must not exceed 2000 characters") | Field constraint defined in DTO |

---

### 90. `PUT {{ _.baseUrl }}/api/v1/reviews/{reviewId}`

- **Microservice:** `review-service`
- **Controller Method:** `ReviewController.updateReview`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdateReviewRequest`

```json
{
  "rating": 1,
  "comment": "sample comment"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `rating` | `Integer` | **YES** | @NotNull(message = "Rating is required"), @Min(value = 1, message = "Rating must be at least 1"), @Max(value = 5, message = "Rating must be at most 5") | Field constraint defined in DTO |
| `comment` | `String` | No | @Size(max = 2000, message = "Comment must not exceed 2000 characters") | Field constraint defined in DTO |

---

### 91. `POST {{ _.baseUrl }}/api/v1/users/email/change-request`

- **Microservice:** `user-service`
- **Controller Method:** `EmailChangeController.initiateEmailChange`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `EmailChangeRequestDto`

```json
{
  "newEmail": "user@example.com",
  "password": "Password@123",
  "reAuthOtpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `newEmail` | `String` | **YES** | @NotBlank(message = "New email must not be blank"), @Email(message = "New email must be a valid email address") | Field constraint defined in DTO |
| `password` | `String` | No | None | Field constraint defined in DTO |
| `reAuthOtpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 92. `POST {{ _.baseUrl }}/api/v1/users/email/verify-old`

- **Microservice:** `user-service`
- **Controller Method:** `EmailChangeController.verifyOldEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VerifyOldEmailDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID must not be blank") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP must not be blank") | Field constraint defined in DTO |

---

### 93. `POST {{ _.baseUrl }}/api/v1/users/email/verify-new`

- **Microservice:** `user-service`
- **Controller Method:** `EmailChangeController.verifyNewEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VerifyNewEmailDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID must not be blank") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP must not be blank") | Field constraint defined in DTO |

---

### 94. `POST {{ _.baseUrl }}/api/v1/users/email/resend-otp`

- **Microservice:** `user-service`
- **Controller Method:** `EmailChangeController.resendEmailChangeOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ResendEmailChangeOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otpSessionId": "sample-uuid-1234",
  "target": "sample target"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |
| `target` | `String` | No | None | Field constraint defined in DTO |

---

### 95. `POST {{ _.baseUrl }}/api/v1/instructors/applications/draft`

- **Microservice:** `user-service`
- **Controller Method:** `InstructorController.saveDraft`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `InstructorApplyRequest`

```json
{
  "subject": "sample subject",
  "specialization": "sample specialization",
  "experience": "sample experience",
  "bio": "sample bio",
  "phone": "9876543210",
  "linkedinUrl": "https://example.com/asset.png",
  "websiteUrl": "https://example.com/asset.png",
  "bankAccountNumber": "sample bankAccountNumber",
  "bankIfsc": "sample bankIfsc",
  "bankName": "sample bankName",
  "panNumber": "sample panNumber",
  "additionalNotes": "sample additionalNotes"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `subject` | `String` | No | @JsonAlias({"subject", "contentType"}) | Field constraint defined in DTO |
| `specialization` | `String` | No | None | Field constraint defined in DTO |
| `experience` | `String` | No | None | Field constraint defined in DTO |
| `bio` | `String` | No | None | Field constraint defined in DTO |
| `phone` | `String` | No | None | Field constraint defined in DTO |
| `linkedinUrl` | `String` | No | @JsonAlias({"linkedinUrl", "linkedIn"}) | Field constraint defined in DTO |
| `websiteUrl` | `String` | No | @JsonAlias({"websiteUrl", "website"}) | Field constraint defined in DTO |
| `bankAccountNumber` | `String` | No | None | Field constraint defined in DTO |
| `bankIfsc` | `String` | No | None | Field constraint defined in DTO |
| `bankName` | `String` | No | None | Field constraint defined in DTO |
| `panNumber` | `String` | No | None | Field constraint defined in DTO |
| `additionalNotes` | `String` | No | None | Field constraint defined in DTO |

---

### 96. `GET {{ _.baseUrl }}/api/v1/instructors/profile`

- **Microservice:** `user-service`
- **Controller Method:** `InstructorProfileController.updateInstructorProfile`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `UpdateUserProfileRequest`

```json
{
  "firstName": "John",
  "lastName": "Doe",
  "email": "user@example.com",
  "mobile": "9876543210",
  "countryCode": "IN",
  "dob": "sample dob",
  "profilePhoto": "sample profilePhoto",
  "coverPhoto": "sample coverPhoto",
  "city": "sample city",
  "state": "sample state",
  "country": "sample country",
  "preferredLanguage": "sample preferredLanguage",
  "organization": "sample organization",
  "skills": "sample skills",
  "fieldOfStudy": "sample fieldOfStudy",
  "highestQualification": "sample highestQualification",
  "gender": "sample gender"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `firstName` | `String` | No | @Size(min = 1, max = 50, message = "First name must be between 1 and 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "First name can only contain letters and spaces") | Field constraint defined in DTO |
| `lastName` | `String` | No | @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters"), @Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Last name can only contain letters and spaces") | Field constraint defined in DTO |
| `email` | `String` | No | @Email(message = "Invalid email format") | Field constraint defined in DTO |
| `mobile` | `String` | No | @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format") | Field constraint defined in DTO |
| `countryCode` | `String` | No | None | Field constraint defined in DTO |
| `dob` | `String` | No | @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date of birth must be in YYYY-MM-DD format") | Field constraint defined in DTO |
| `profilePhoto` | `String` | No | None | Field constraint defined in DTO |
| `coverPhoto` | `String` | No | None | Field constraint defined in DTO |
| `city` | `String` | No | @Size(max = 100, message = "City must not exceed 100 characters") | Field constraint defined in DTO |
| `state` | `String` | No | @Size(max = 100, message = "State must not exceed 100 characters") | Field constraint defined in DTO |
| `country` | `String` | No | @Size(max = 100, message = "Country must not exceed 100 characters") | Field constraint defined in DTO |
| `preferredLanguage` | `String` | No | None | Field constraint defined in DTO |
| `organization` | `String` | No | @Size(max = 200, message = "Organization must not exceed 200 characters") | Field constraint defined in DTO |
| `skills` | `String` | No | @Size(max = 500, message = "Skills must not exceed 500 characters") | Field constraint defined in DTO |
| `fieldOfStudy` | `String` | No | @Size(max = 200, message = "Field of study must not exceed 200 characters") | Field constraint defined in DTO |
| `highestQualification` | `String` | No | @Size(max = 200, message = "Highest qualification must not exceed 200 characters") | Field constraint defined in DTO |
| `gender` | `String` | No | None | Field constraint defined in DTO |

---

### 97. `POST {{ _.baseUrl }}/api/v1/users/change-password`

- **Microservice:** `user-service`
- **Controller Method:** `PasswordChangeController.initiatePasswordChange`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `PasswordChangeDto`

```json
{
  "oldPassword": "Password@123",
  "newPassword": "Password@123",
  "confirmPassword": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `oldPassword` | `String` | **YES** | @NotBlank(message = "Old password is required.") | Field constraint defined in DTO |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required.") | Field constraint defined in DTO |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required.") | Field constraint defined in DTO |

---

### 98. `POST {{ _.baseUrl }}/api/v1/users/change-password/verify-otp`

- **Microservice:** `user-service`
- **Controller Method:** `PasswordChangeController.verifyPasswordOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `VerifyPasswordOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otp": "sample otp"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Field constraint defined in DTO |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Field constraint defined in DTO |

---

### 99. `POST {{ _.baseUrl }}/api/v1/users/change-password/resend-otp`

- **Microservice:** `user-service`
- **Controller Method:** `PasswordChangeController.resendPasswordOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ResendPasswordOtpDto`

```json
{
  "sessionId": "sample-uuid-1234",
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Field constraint defined in DTO |
| `otpSessionId` | `String` | No | None | Field constraint defined in DTO |

---

### 100. `POST {{ _.baseUrl }}/api/v1/auth/register`

- **Microservice:** `user-service`
- **Controller Method:** `RegistrationController.registerJson`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `RegisterRequest`

```json
{
  "email": "user@example.com",
  "password": "Password@123",
  "confirmPassword": "Password@123",
  "firstName": "John",
  "lastName": "Doe",
  "mobileNumber": "9876543210",
  "countryCode": "IN",
  "dob": "sample dob",
  "profilePhoto": "sample profilePhoto",
  "city": "sample city",
  "state": "sample state",
  "country": "sample country",
  "preferredLanguage": "sample preferredLanguage",
  "organization": "sample organization",
  "skills": {},
  "fieldOfStudy": "sample fieldOfStudy",
  "highestQualification": "sample highestQualification"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | **YES** | @NotBlank(message = "Email is required"), @Email(message = "Please provide a valid email address") | Field constraint defined in DTO |
| `password` | `String` | **YES** | @NotBlank(message = "Password is required"), @Size(min = 8, message = "Password must be at least 8 characters") | Field constraint defined in DTO |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required") | Field constraint defined in DTO |
| `firstName` | `String` | **YES** | @NotBlank(message = "First name is required") | Field constraint defined in DTO |
| `lastName` | `String` | **YES** | @NotBlank(message = "Last name is required") | Field constraint defined in DTO |
| `mobileNumber` | `String` | No | @JsonAlias({"mobileNumber", "mobile"}), @Pattern(regexp = "^\\d{6,12}$", message = "Mobile number must be 6-12 digits") | Field constraint defined in DTO |
| `countryCode` | `String` | No | None | Field constraint defined in DTO |
| `dob` | `String` | No | None | Field constraint defined in DTO |
| `profilePhoto` | `String` | No | None | Field constraint defined in DTO |
| `city` | `String` | No | None | Field constraint defined in DTO |
| `state` | `String` | No | None | Field constraint defined in DTO |
| `country` | `String` | No | None | Field constraint defined in DTO |
| `preferredLanguage` | `String` | No | None | Field constraint defined in DTO |
| `organization` | `String` | No | None | Field constraint defined in DTO |
| `skills` | `Object` | No | None | Field constraint defined in DTO |
| `fieldOfStudy` | `String` | No | None | Field constraint defined in DTO |
| `highestQualification` | `String` | No | None | Field constraint defined in DTO |

---

### 101. `POST {{ _.baseUrl }}/api/v1/auth/register/resend-otp`

- **Microservice:** `user-service`
- **Controller Method:** `RegistrationController.resendRegistrationOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ResendRegistrationOtpRequest`

```json
{
  "otpSessionId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `otpSessionId` | `String` | **YES** | @NotBlank(message = "OTP session is required") | Field constraint defined in DTO |

---

### 102. `PATCH {{ _.baseUrl }}/api/v1/auth/register/email`

- **Microservice:** `user-service`
- **Controller Method:** `RegistrationController.changeRegistrationEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ChangeRegistrationEmailRequest`

```json
{
  "otpSessionId": "sample-uuid-1234",
  "email": "user@example.com"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `otpSessionId` | `String` | **YES** | @NotBlank(message = "OTP session is required") | Field constraint defined in DTO |
| `email` | `String` | **YES** | @NotBlank(message = "Email is required"), @Email(message = "Please provide a valid email address") | Field constraint defined in DTO |

---

### 103. `POST {{ _.baseUrl }}/api/v1/auth/verify-email`

- **Microservice:** `user-service`
- **Controller Method:** `RegistrationController.verifyEmail`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `com.user.register.dto.unified.VerifyOtpRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 104. `POST {{ _.baseUrl }}/api/v1/auth/login`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.login`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `LoginRequest`

```json
{
  "email": "user@example.com",
  "password": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | No | None | Field constraint defined in DTO |
| `password` | `String` | No | None | Field constraint defined in DTO |

---

### 105. `POST {{ _.baseUrl }}/api/v1/auth/login/otp/request`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.requestLoginOtp`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `RequestOtpRequest`

```json
{
  "email": "user@example.com"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `email` | `String` | **YES** | @NotBlank(message = "Email is required"), @Email(message = "Please provide a valid email address") | Field constraint defined in DTO |

---

### 106. `POST {{ _.baseUrl }}/api/v1/auth/password/reset`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.resetPassword`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ResetPasswordRequest`

```json
{
  "resetToken": "sample resetToken",
  "newPassword": "Password@123",
  "confirmPassword": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `resetToken` | `String` | No | None | Field constraint defined in DTO |
| `newPassword` | `String` | No | None | Field constraint defined in DTO |
| `confirmPassword` | `String` | No | None | Field constraint defined in DTO |

---

### 107. `POST {{ _.baseUrl }}/api/v1/auth/change-password`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.changePassword`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `ChangePasswordRequest`

```json
{
  "currentPassword": "Password@123",
  "newPassword": "Password@123",
  "confirmPassword": "Password@123"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `currentPassword` | `String` | **YES** | @NotBlank(message = "Current password is required") | Field constraint defined in DTO |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required"), @Size(min = 8, message = "Password must be at least 8 characters") | Field constraint defined in DTO |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required") | Field constraint defined in DTO |

---

### 108. `POST {{ _.baseUrl }}/api/v1/auth/switch-role`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.switchRole`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `com.user.register.dto.SwitchRoleRequest`

```json
{}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| * | * | * | Dynamic / Map Payload | Validated via custom logic in service |

---

### 109. `POST {{ _.baseUrl }}/api/v1/auth/social-login`

- **Microservice:** `user-service`
- **Controller Method:** `UnifiedAuthenticationController.socialLogin`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `SocialLoginRequest`

```json
{
  "provider": "sample-uuid-1234",
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "profilePhoto": "sample profilePhoto",
  "providerId": "sample-uuid-1234",
  "token": "sample token"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `provider` | `String` | No | None | Field constraint defined in DTO |
| `email` | `String` | No | None | Field constraint defined in DTO |
| `firstName` | `String` | No | None | Field constraint defined in DTO |
| `lastName` | `String` | No | None | Field constraint defined in DTO |
| `profilePhoto` | `String` | No | None | Field constraint defined in DTO |
| `providerId` | `String` | No | None | Field constraint defined in DTO |
| `token` | `String` | No | None | Field constraint defined in DTO |

---

### 110. `POST {{ _.baseUrl }}/api/v1/wishlist`

- **Microservice:** `wishlist-service`
- **Controller Method:** `WishlistController.add`
- **Content-Type:** `application/json`
- **Authentication:** Standard JWT Bearer
- **Request Body DTO:** `WishlistCreateRequest`

```json
{
  "courseId": 1,
  "instructorId": "sample-uuid-1234"
}
```

**Field Contracts & Constraints:**

| Field Name | Type | Required? | Bean Validation Annotations | Meaning & Constraints |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Field constraint defined in DTO |
| `instructorId` | `String` | **YES** | @NotBlank(message = "Instructor ID is required") | Field constraint defined in DTO |

---


