# 03 — Request Body & DTO Validation Audit

**Audit Scope:** Java Bean Validation Annotations (`@Valid`, `@Validated`, Jakarta Constraints)  
**Total Unique DTOs Audited:** 110  

---

## 1. Validation Architecture & Constraint Enforcement

In Asivo LMS, all client requests carrying JSON bodies are intercepted and validated before controller method execution using Jakarta Bean Validation (`jakarta.validation.constraints`).

When a request violates constraint rules:
1. Spring Boot throws `MethodArgumentNotValidException` or `ConstraintViolationException`.
2. The service's `GlobalExceptionHandler` (`@RestControllerAdvice`) intercepts the exception.
3. A standardized error response is returned with HTTP `400 BAD REQUEST`:
```json
{
  "timestamp": "2026-11-05T00:02:46.747762342Z",
  "status": 400,
  "code": "VALIDATION_ERROR",
  "message": "Validation failed for request object",
  "path": "/api/v1/auth/register",
  "traceId": "9e3a15df-1d24-4843-96af-5aaacdc4374c",
  "fieldErrors": {
    "confirmPassword": "Confirm password is required",
    "email": "Please provide a valid email address",
    "password": "Password must be at least 8 characters"
  }
}
```

---

## 2. Exhaustive DTO Field Specifications

### `Object>` (admin-service)

*DTO structure is dynamically validated or generic map payload.*

### `AdminRegisterRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `password` | `String` | No | None | Minimum 8 characters |
| `confirmPassword` | `String` | No | None | Minimum 8 characters |
| `assignedService` | `String` | No | None | Standard field |
| `firstName` | `String` | No | None | Standard field |
| `lastName` | `String` | No | None | Standard field |
| `mobileNumber` | `String` | No | None | 6-12 digits regex |
| `alternateMobileNumber` | `String` | No | None | 6-12 digits regex |

### `AdminLoginRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `password` | `String` | No | None | Minimum 8 characters |

### `LoginOtpRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |

### `LoginOtpVerifyRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `otp` | `String` | No | None | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |

### `ResendOtpRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `otpSessionId` | `String` | No | None | Standard field |

### `ForgotPasswordRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |

### `VerifyOtpRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `otp` | `String` | No | None | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |

### `PasswordResetRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `otp` | `String` | No | None | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |
| `newPassword` | `String` | No | None | Minimum 8 characters |
| `confirmPassword` | `String` | No | None | Minimum 8 characters |

### `UpdateAdminProfileRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `firstName` | `String` | No | @Size(min = 1, max = 50, message = "firstName must be between 1 and 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "firstName contains invalid characters") | Standard field |
| `lastName` | `String` | No | @Size(min = 1, max = 50, message = "lastName must be between 1 and 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s.'-]+$", message = "lastName contains invalid characters") | Standard field |
| `profilePhoto` | `String` | No | None | Standard field |
| `coverPhoto` | `String` | No | @Size(max = 500, message = "coverPhoto URL must not exceed 500 characters") | Standard field |
| `mobileNumber` | `String` | No | @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "mobileNumber must be a valid phone number") | 6-12 digits regex |
| `preferredLanguage` | `String` | No | @ValidLanguage | Standard field |
| `city` | `String` | No | @Size(max = 50, message = "city must not exceed 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "city contains invalid characters") | Standard field |
| `state` | `String` | No | @Size(max = 50, message = "state must not exceed 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "state contains invalid characters") | Standard field |
| `country` | `String` | No | @Size(max = 50, message = "country must not exceed 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s.'-]*$", message = "country contains invalid characters") | Standard field |

### `AdminEmailChangeRequestDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `newEmail` | `String` | **YES** | @NotBlank(message = "New email is required.")<br>@Email(message = "New email must be a valid email address.") | RFC 5322 Email format |
| `password` | `String` | No | None | Minimum 8 characters |
| `reAuthOtpSessionId` | `String` | No | None | Standard field |

### `AdminVerifyOldEmailDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Standard field |

### `AdminVerifyNewEmailDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Standard field |

### `AdminResendEmailChangeOtpDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |
| `target` | `String` | No | None | Standard field |

### `AdminPasswordChangeDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `oldPassword` | `String` | **YES** | @NotBlank(message = "Old password is required.") | Minimum 8 characters |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required.") | Minimum 8 characters |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required.") | Minimum 8 characters |

### `VerifyAdminPasswordOtpDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Standard field |

### `AdminResendPasswordOtpDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |

### `UpdateUserStatusRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `status` | `String` | No | None | Standard field |
| `applicationStatus` | `String` | No | None | Standard field |

### `CmsTestimonial` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id<br>@GeneratedValue(strategy = GenerationType.UUID) | Standard field |
| `authorName` | `String` | No | @Column(name = "author_name", nullable = false, length = 100) | Standard field |
| `authorRole` | `String` | No | @Column(name = "author_role", length = 100) | Standard field |
| `avatarUrl` | `String` | No | @Column(name = "avatar_url", length = 500) | Standard field |
| `content` | `String` | No | @Column(nullable = false, columnDefinition = "TEXT") | Standard field |
| `rating` | `Double` | No | None | Standard field |
| `company` | `String` | No | @Column(length = 100) | Standard field |
| `displayOrder` | `Integer` | No | None | Standard field |
| `isVisible` | `Boolean` | No | None | Standard field |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Standard field |

### `List<CmsWebsiteStatistic>` (admin-service)

*DTO structure is dynamically validated or generic map payload.*

### `String>` (admin-service)

*DTO structure is dynamically validated or generic map payload.*

### `CmsSeoMetadata` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id<br>@GeneratedValue(strategy = GenerationType.UUID) | Standard field |
| `pageKey` | `String` | No | @Column(name = "page_key", nullable = false, unique = true, length = 50) | Standard field |
| `title` | `String` | No | @Column(length = 200) | Standard field |
| `description` | `String` | No | @Column(columnDefinition = "TEXT") | Standard field |
| `keywords` | `String` | No | @Column(length = 500) | Standard field |
| `canonicalUrl` | `String` | No | @Column(name = "canonical_url", length = 500) | Standard field |
| `ogTitle` | `String` | No | @Column(name = "og_title", length = 200) | Standard field |
| `ogDescription` | `String` | No | @Column(name = "og_description", columnDefinition = "TEXT") | Standard field |
| `ogImage` | `String` | No | @Column(name = "og_image", length = 500) | Standard field |
| `robotsDirective` | `String` | No | None | Standard field |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Standard field |

### `HeroDto` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `badgeText` | `String` | No | None | Standard field |
| `verificationLabel` | `String` | No | None | Standard field |
| `heading` | `String` | No | None | Standard field |
| `headingEmphasis` | `String` | No | None | Standard field |
| `description` | `String` | No | None | Standard field |
| `primaryCta` | `CtaDto` | No | None | Standard field |
| `secondaryCta` | `CtaDto` | No | None | Standard field |
| `searchPlaceholder` | `String` | No | None | Standard field |
| `searchVisible` | `boolean` | No | None | Standard field |
| `textAlignment` | `String` | No | None | Standard field |
| `backgroundImageUrl` | `String` | No | None | Standard field |
| `mobileImageUrl` | `String` | No | None | 6-12 digits regex |
| `sectionVisible` | `boolean` | No | None | Standard field |

### `VisibilityRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `isVisible` | `Boolean` | No | None | Standard field |

### `PublishRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `changeSummary` | `String` | No | None | Standard field |

### `CmsNavigationItem` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id<br>@GeneratedValue(strategy = GenerationType.UUID) | Standard field |
| `label` | `String` | No | @Column(nullable = false, length = 100) | Standard field |
| `destination` | `String` | No | @Column(nullable = false, length = 255) | Standard field |
| `itemType` | `String` | No | None | Standard field |
| `displayOrder` | `Integer` | No | None | Standard field |
| `isVisible` | `Boolean` | No | None | Standard field |
| `openInNewTab` | `Boolean` | No | None | Standard field |
| `requiresAuth` | `Boolean` | No | None | Standard field |
| `parentId` | `UUID` | No | @Column(name = "parent_id") | Standard field |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Standard field |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Standard field |

### `ReorderRequest` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `order` | `List<Object>` | No | None | Standard field |

### `CmsSection` (admin-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `UUID` | No | @Id<br>@GeneratedValue(strategy = GenerationType.UUID) | Standard field |
| `pageKey` | `String` | No | None | Standard field |
| `sectionKey` | `String` | No | @Column(name = "section_key", nullable = false, length = 50) | Standard field |
| `sectionType` | `String` | No | @Column(name = "section_type", nullable = false, length = 50) | Standard field |
| `title` | `String` | No | @Column(length = 200) | Standard field |
| `contentJson` | `String` | No | @Column(name = "content_json", columnDefinition = "TEXT", nullable = false) | Standard field |
| `displayOrder` | `Integer` | No | None | Standard field |
| `isVisible` | `Boolean` | No | None | Standard field |
| `createdAt` | `LocalDateTime` | No | @Column(name = "created_at", updatable = false) | Standard field |
| `updatedAt` | `LocalDateTime` | No | @Column(name = "updated_at") | Standard field |

### `CartRequest` (cart-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `instructorId` | `String` | **YES** | @NotBlank(message = "Instructor ID is required") | Standard field |
| `courseName` | `String` | No | None | Standard field |
| `price` | `Double` | No | None | Standard field |

### `CouponRequest` (cart-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Standard field |

### `com.lms.cart_service.dto.CartRequest` (cart-service)

*DTO structure is dynamically validated or generic map payload.*

### `CouponCreateRequest` (coupon-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `code` | `String` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `description` | `String` | No | None | Standard field |
| `discountType` | `String` | No | None | Standard field |
| `discountValue` | `Double` | No | None | Standard field |
| `minimumOrderAmount` | `Double` | No | None | Standard field |
| `maximumDiscountAmount` | `Double` | No | None | Standard field |
| `usageLimit` | `Integer` | No | None | Standard field |
| `usageLimitPerUser` | `Integer` | No | None | Standard field |
| `validFrom` | `Instant` | No | None | Standard field |
| `validUntil` | `Instant` | No | None | Standard field |
| `applicableTo` | `String` | No | None | Standard field |
| `applicableCourseIds` | `List<String>` | No | None | Standard field |
| `stackable` | `Boolean` | No | None | Standard field |
| `status` | `String` | No | None | Standard field |

### `BulkRequest` (coupon-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `campaignName` | `String` | No | None | Standard field |
| `discountType` | `String` | No | None | Standard field |
| `discountValue` | `Double` | No | None | Standard field |
| `totalCoupons` | `Integer` | No | None | Standard field |
| `startTime` | `LocalDateTime` | No | None | Standard field |
| `expiryDate` | `LocalDateTime` | No | None | Standard field |
| `creatorRole` | `String` | No | None | Standard field |
| `courseId` | `String` | No | None | Standard field |

### `ValidateRequest` (coupon-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Standard field |
| `courseId` | `Long` | No | None | Standard field |
| `price` | `Double` | No | None | Standard field |

### `AutoApplyRequest` (coupon-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Standard field |
| `price` | `Double` | No | None | Standard field |

### `RedeemRequest` (coupon-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `couponCode` | `String` | No | None | Standard field |
| `courseId` | `Long` | No | None | Standard field |

### `AssignmentRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Standard field |
| `sectionId` | `Long` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `description` | `String` | No | None | Standard field |
| `instructions` | `String` | No | None | Standard field |
| `maxScore` | `Integer` | No | None | Standard field |
| `dueDate` | `LocalDateTime` | No | None | Standard field |
| `allowedFileTypes` | `String` | No | None | Standard field |
| `maxFileSizeBytes` | `Long` | No | None | Standard field |

### `SubmissionRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `submissionText` | `String` | No | None | Standard field |
| `fileUrl` | `String` | No | None | Standard field |

### `GradingRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `score` | `Integer` | No | None | Standard field |
| `feedback` | `String` | No | None | Standard field |

### `BannerCreateRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required")<br>@Size(max = 200, message = "Title must not exceed 200 characters") | Standard field |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required")<br>@Size(max = 2000, message = "Description must not exceed 2000 characters") | Standard field |
| `imageUrl` | `String` | No | None | Standard field |
| `mobileImageUrl` | `String` | No | None | 6-12 digits regex |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Standard field |
| `ctaText` | `String` | **YES** | @NotBlank(message = "CTA text is required")<br>@Size(max = 100, message = "CTA text must not exceed 100 characters") | Standard field |
| `ctaUrl` | `String` | **YES** | @NotBlank(message = "CTA URL is required")<br>@Size(max = 500, message = "CTA URL must not exceed 500 characters") | Standard field |
| `courseId` | `Long` | No | None | Standard field |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required")<br>@Min(value = 1, message = "Display order must be at least 1") | Standard field |
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Standard field |
| `targetType` | `BannerTargetType` | No | None | Standard field |
| `startDate` | `Instant` | No | None | Standard field |
| `endDate` | `Instant` | No | None | Standard field |
| `overlayType` | `String` | No | None | Standard field |
| `overlayColor` | `String` | No | None | Standard field |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90")<br>@Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Standard field |
| `gradientDirection` | `String` | No | None | Standard field |
| `headingColor` | `String` | No | None | Standard field |
| `descriptionColor` | `String` | No | None | Standard field |
| `textShadowEnabled` | `Boolean` | No | None | Standard field |
| `contentAlignment` | `String` | No | None | Standard field |
| `verticalAlignment` | `String` | No | None | Standard field |

### `BannerUpdateRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required")<br>@Size(max = 200, message = "Title must not exceed 200 characters") | Standard field |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required")<br>@Size(max = 2000, message = "Description must not exceed 2000 characters") | Standard field |
| `imageUrl` | `String` | No | None | Standard field |
| `mobileImageUrl` | `String` | No | None | 6-12 digits regex |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Standard field |
| `ctaText` | `String` | **YES** | @NotBlank(message = "CTA text is required")<br>@Size(max = 100, message = "CTA text must not exceed 100 characters") | Standard field |
| `ctaUrl` | `String` | **YES** | @NotBlank(message = "CTA URL is required")<br>@Size(max = 500, message = "CTA URL must not exceed 500 characters") | Standard field |
| `courseId` | `Long` | No | None | Standard field |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required")<br>@Min(value = 1, message = "Display order must be at least 1") | Standard field |
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Standard field |
| `targetType` | `BannerTargetType` | No | None | Standard field |
| `startDate` | `Instant` | No | None | Standard field |
| `endDate` | `Instant` | No | None | Standard field |
| `overlayType` | `String` | No | None | Standard field |
| `overlayColor` | `String` | No | None | Standard field |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90")<br>@Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Standard field |
| `gradientDirection` | `String` | No | None | Standard field |
| `headingColor` | `String` | No | None | Standard field |
| `descriptionColor` | `String` | No | None | Standard field |
| `textShadowEnabled` | `Boolean` | No | None | Standard field |
| `contentAlignment` | `String` | No | None | Standard field |
| `verticalAlignment` | `String` | No | None | Standard field |

### `BannerPartialUpdateRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | No | @Size(max = 200, message = "Title must not exceed 200 characters") | Standard field |
| `description` | `String` | No | @Size(max = 2000, message = "Description must not exceed 2000 characters") | Standard field |
| `imageUrl` | `String` | No | None | Standard field |
| `mobileImageUrl` | `String` | No | None | 6-12 digits regex |
| `altText` | `String` | No | @Size(max = 200, message = "Alt text must not exceed 200 characters") | Standard field |
| `ctaText` | `String` | No | @Size(max = 100, message = "CTA text must not exceed 100 characters") | Standard field |
| `ctaUrl` | `String` | No | @Size(max = 500, message = "CTA URL must not exceed 500 characters") | Standard field |
| `courseId` | `Long` | No | None | Standard field |
| `displayOrder` | `Integer` | No | @Min(value = 1, message = "Display order must be at least 1") | Standard field |
| `status` | `BannerStatus` | No | None | Standard field |
| `targetType` | `BannerTargetType` | No | None | Standard field |
| `startDate` | `Instant` | No | None | Standard field |
| `endDate` | `Instant` | No | None | Standard field |
| `overlayType` | `String` | No | None | Standard field |
| `overlayColor` | `String` | No | None | Standard field |
| `overlayOpacity` | `Integer` | No | @Min(value = 0, message = "Overlay opacity must be between 0 and 90")<br>@Max(value = 90, message = "Overlay opacity must be between 0 and 90") | Standard field |
| `gradientDirection` | `String` | No | None | Standard field |
| `headingColor` | `String` | No | None | Standard field |
| `descriptionColor` | `String` | No | None | Standard field |
| `textShadowEnabled` | `Boolean` | No | None | Standard field |
| `contentAlignment` | `String` | No | None | Standard field |
| `verticalAlignment` | `String` | No | None | Standard field |

### `BannerStatusUpdateRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `status` | `BannerStatus` | **YES** | @NotNull(message = "Status is required") | Standard field |

### `BannerReorderRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `banners` | `List<BannerOrderItem>` | **YES** | @NotEmpty(message = "Banner list cannot be empty")<br>@Valid | Standard field |
| `id` | `Long` | **YES** | @NotNull(message = "Banner ID is required") | Standard field |
| `displayOrder` | `Integer` | **YES** | @NotNull(message = "Display order is required") | Standard field |

### `RevokeRequest` (course-service)

*DTO structure is dynamically validated or generic map payload.*

### `CourseRequestDTO` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required")<br>@Size(min = 3, max = 100, message = "Title must be between 3 and 100 characters") | Standard field |
| `subtitle` | `String` | No | @Size(max = 200, message = "Subtitle must not exceed 200 characters") | Standard field |
| `description` | `String` | **YES** | @NotBlank(message = "Description is required")<br>@Size(min = 10, max = 2000, message = "Description must be between 10 and 2000 characters") | Standard field |
| `category` | `String` | **YES** | @NotBlank(message = "Category is required")<br>@Size(max = 50, message = "Category must not exceed 50 characters") | Standard field |
| `level` | `String` | No | @Size(max = 50, message = "Level must not exceed 50 characters") | Standard field |
| `language` | `String` | No | @Size(max = 50, message = "Language must not exceed 50 characters") | Standard field |
| `price` | `BigDecimal` | **YES** | @NotNull(message = "Price is required")<br>@DecimalMin(value = "0.0", message = "Price must be at least 0.0") | Standard field |
| `thumbnail` | `String` | No | None | Standard field |
| `instructorId` | `UUID` | **YES** | @NotNull(message = "Instructor ID is required") | Standard field |
| `status` | `String` | No | @Pattern(regexp = "DRAFT|PUBLISHED|ARCHIVED", message = "Status must be DRAFT, PUBLISHED, or ARCHIVED") | Standard field |
| `premium` | `Boolean` | No | None | Standard field |

### `Course` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | @Id<br>@GeneratedValue(strategy = GenerationType.IDENTITY) | Standard field |
| `title` | `String` | No | None | Standard field |
| `subtitle` | `String` | No | None | Standard field |
| `description` | `String` | No | @Column(length = 2000) | Standard field |
| `category` | `String` | No | None | Standard field |
| `level` | `String` | No | None | Standard field |
| `language` | `String` | No | None | Standard field |
| `price` | `BigDecimal` | No | None | Standard field |
| `thumbnail` | `String` | No | None | Standard field |
| `instructorId` | `UUID` | No | None | Standard field |
| `instructorName` | `String` | No | None | Standard field |
| `status` | `String` | No | None | Standard field |
| `isPublished` | `Boolean` | No | @Column(insertable = false, updatable = false) | Standard field |
| `premium` | `Boolean` | No | None | Standard field |
| `searchCount` | `Long` | No | None | Standard field |
| `viewCount` | `Long` | No | None | Standard field |

### `CourseFAQDTO` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | None | Standard field |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `question` | `String` | **YES** | @NotBlank(message = "Question is required") | Standard field |
| `answer` | `String` | **YES** | @NotBlank(message = "Answer is required") | Standard field |
| `displayOrder` | `Integer` | No | None | Standard field |

### `CourseMaterialsDTO` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | None | Standard field |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `materialName` | `String` | **YES** | @NotBlank(message = "Material name is required")<br>@Size(max = 255, message = "Material name must not exceed 255 characters") | Standard field |
| `materialType` | `String` | **YES** | @NotBlank(message = "Material type is required")<br>@Size(max = 50, message = "Material type must not exceed 50 characters") | Standard field |
| `fileUrl` | `String` | **YES** | @NotBlank(message = "File URL is required") | Standard field |
| `fileSize` | `Long` | No | None | Standard field |

### `CoursePreview` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | @Id<br>@GeneratedValue(strategy = GenerationType.IDENTITY) | Standard field |
| `title` | `String` | No | None | Standard field |
| `videoUrl` | `String` | No | None | Standard field |
| `duration` | `Integer` | No | None | Standard field |
| `course` | `Course` | No | @ManyToOne<br>@JoinColumn(name = "course_id") | Standard field |

### `UpdatePreviewRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | No | None | Standard field |
| `videoUrl` | `String` | No | None | Standard field |
| `duration` | `Integer` | No | None | Standard field |

### `CourseRequirementsDTO` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | None | Standard field |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `requirementType` | `String` | **YES** | @NotBlank(message = "Requirement type is required")<br>@Size(max = 50, message = "Requirement type must not exceed 50 characters") | Standard field |
| `requirementText` | `String` | **YES** | @NotBlank(message = "Requirement text is required") | Standard field |

### `EnrollmentRequest` (course-service)

*DTO structure is dynamically validated or generic map payload.*

### `LearningOutcomesDTO` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | None | Standard field |
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `outcomeText` | `String` | **YES** | @NotBlank(message = "Outcome text is required") | Standard field |
| `skillCategory` | `String` | No | @Size(max = 50, message = "Skill category must not exceed 50 characters") | Standard field |

### `Lecture` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | @Id<br>@GeneratedValue(strategy = GenerationType.IDENTITY) | Standard field |
| `title` | `String` | No | None | Standard field |
| `description` | `String` | No | None | Standard field |
| `videoUrl` | `String` | No | None | Standard field |
| `duration` | `Integer` | No | None | Standard field |
| `orderIndex` | `Integer` | No | None | Standard field |
| `previewEnabled` | `Boolean` | No | None | Standard field |
| `resources` | `String` | No | None | Standard field |
| `type` | `LectureType` | No | None | Standard field |
| `section` | `Section` | No | @ManyToOne<br>@JoinColumn(name = "section_id")<br>@JsonIgnore | Standard field |

### `LiveClassRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `sectionId` | `Long` | No | None | Standard field |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required")<br>@Size(max = 255, message = "Title must not exceed 255 characters") | Standard field |
| `description` | `String` | No | @Size(max = 2000, message = "Description must not exceed 2000 characters") | Standard field |
| `meetingUrl` | `String` | No | None | Standard field |
| `meetingProvider` | `String` | **YES** | @NotNull(message = "Meeting provider is required") | Standard field |
| `scheduledStartTime` | `LocalDateTime` | **YES** | @NotNull(message = "Scheduled start time is required") | Standard field |
| `scheduledEndTime` | `LocalDateTime` | **YES** | @NotNull(message = "Scheduled end time is required") | Standard field |
| `maxParticipants` | `Integer` | No | @Positive(message = "Max participants must be positive") | Standard field |

### `LiveClassCompleteRequest` (course-service)

*DTO structure is dynamically validated or generic map payload.*

### `LectureProgressRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `progressPercentage` | `Integer` | No | None | Standard field |

### `AnswerRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `questionId` | `Long` | No | None | Standard field |
| `selectedOptionIds` | `List<Long>` | No | None | Standard field |

### `QuizRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Standard field |
| `sectionId` | `Long` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `description` | `String` | No | None | Standard field |
| `instructions` | `String` | No | None | Standard field |
| `timeLimitMinutes` | `Integer` | No | None | Standard field |
| `maxAttempts` | `Integer` | No | None | Standard field |
| `passingScore` | `Integer` | No | None | Standard field |

### `QuestionRequest` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `questionText` | `String` | No | None | Standard field |
| `questionType` | `String` | No | None | Standard field |
| `marks` | `Integer` | No | None | Standard field |
| `orderIndex` | `Integer` | No | None | Standard field |
| `explanation` | `String` | No | None | Standard field |
| `options` | `List<OptionRequest>` | No | None | Standard field |

### `Section` (course-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `id` | `Long` | No | @Id<br>@GeneratedValue(strategy = GenerationType.IDENTITY) | Standard field |
| `title` | `String` | No | None | Standard field |
| `orderIndex` | `Integer` | No | None | Standard field |
| `course` | `Course` | No | @ManyToOne<br>@JoinColumn(name = "course_id")<br>@JsonIgnore | Standard field |
| `lectures` | `List<Lecture>` | No | None | Standard field |

### `AnnouncementRequest` (instructor-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |

### `GradeRequestDTO` (instructor-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `studentId` | `String` | No | None | Standard field |
| `grade` | `Object` | No | None | Standard field |

### `CourseMessageRequest` (instructor-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `subject` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |

### `ModuleRequest` (instructor-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Module title is required")<br>@Size(max = 255, message = "Module title must be at most 255 characters") | Standard field |
| `description` | `String` | **YES** | @NotBlank(message = "Module description is required")<br>@Size(max = 2000, message = "Module description must be at most 2000 characters") | Standard field |

### `BroadcastRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `userIds` | `List<String>` | No | None | Standard field |
| `templateName` | `String` | No | None | Standard field |
| `variables` | `Map<String, String>` | No | None | Standard field |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Standard field |
| `message` | `String` | **YES** | @NotBlank(message = "Message is required") | Standard field |
| `channel` | `String` | No | None | Standard field |

### `NotificationSettingsRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `emailEnabled` | `Boolean` | No | None | RFC 5322 Email format |
| `pushEnabled` | `Boolean` | No | None | Standard field |
| `smsEnabled` | `Boolean` | No | None | Standard field |

### `CreateAnnouncementRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank | Standard field |
| `message` | `String` | **YES** | @NotBlank | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `scheduledAt` | `LocalDateTime` | No | None | Standard field |
| `sendToAll` | `Boolean` | **YES** | @NotNull | Standard field |
| `courseId` | `Long` | No | None | Standard field |
| `createdBy` | `UUID` | No | None | Standard field |

### `AssignmentReminderRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Standard field |
| `assignmentId` | `UUID` | No | None | Standard field |
| `instructorId` | `UUID` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |
| `dueDate` | `LocalDateTime` | No | None | Standard field |
| `sendToAll` | `Boolean` | No | None | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `channels` | `List<String>` | No | None | Standard field |

### `CertificateNotifyRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Standard field |
| `certificateId` | `UUID` | No | None | Standard field |
| `instructorId` | `UUID` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |
| `issuedAt` | `LocalDateTime` | No | None | Standard field |
| `sendToAll` | `Boolean` | No | None | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `channels` | `List<String>` | No | None | Standard field |

### `CourseNotificationRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |
| `sendToAll` | `Boolean` | No | None | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `channels` | `List<String>` | No | None | Standard field |

### `DeviceTokenRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `token` | `String` | **YES** | @NotBlank(message = "Device token is required")<br>@JsonAlias({"deviceToken", "fcmToken", "pushToken"}) | Standard field |
| `deviceType` | `String` | No | None | Standard field |
| `deviceId` | `String` | No | None | Standard field |

### `InstructorNotificationRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |
| `sendToAll` | `Boolean` | No | None | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `channels` | `List<String>` | No | None | Standard field |

### `LiveClassReminderRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | No | None | Standard field |
| `instructorId` | `UUID` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |
| `message` | `String` | No | None | Standard field |
| `classStartTime` | `LocalDateTime` | No | None | Standard field |
| `sendToAll` | `Boolean` | No | None | Standard field |
| `userIds` | `List<UUID>` | No | None | Standard field |
| `channels` | `List<String>` | No | None | Standard field |

### `CreateNotificationRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank | Standard field |
| `message` | `String` | **YES** | @NotBlank | Standard field |
| `userIds` | `List<UUID>` | **YES** | @NotEmpty | Standard field |
| `channels` | `List<ChannelType>` | **YES** | @NotEmpty | Standard field |
| `priority` | `Priority` | No | None | Standard field |

### `BulkNotificationRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `notifications` | `List<CreateNotificationRequest>` | **YES** | @NotEmpty | Standard field |

### `UpdatePreferenceRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `emailEnabled` | `Boolean` | No | None | RFC 5322 Email format |
| `pushEnabled` | `Boolean` | No | None | Standard field |
| `inAppEnabled` | `Boolean` | No | None | Standard field |

### `PushNotificationRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Standard field |
| `body` | `String` | **YES** | @NotBlank(message = "Body is required") | Standard field |
| `topic` | `String` | No | None | Standard field |
| `userIds` | `List<String>` | No | None | Standard field |
| `data` | `Map<String, String>` | No | None | Standard field |

### `TemplateRequest` (notification-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `name` | `String` | **YES** | @NotBlank(message = "Template name is required") | Standard field |
| `title` | `String` | **YES** | @NotBlank(message = "Title is required") | Standard field |
| `content` | `String` | **YES** | @NotBlank(message = "Content is required") | Standard field |
| `channel` | `String` | No | None | Standard field |

### `CreateOrderRequest` (order-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `userId` | `String` | No | None | Standard field |
| `courseIds` | `List<Long>` | No | None | Standard field |
| `totalAmount` | `Double` | No | None | Standard field |
| `couponCode` | `String` | No | None | Standard field |

### `PaymentRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Standard field |
| `firstName` | `String` | No | None | Standard field |
| `email` | `String` | No | None | RFC 5322 Email format |
| `phone` | `String` | No | None | 6-12 digits regex |
| `payerUserId` | `String` | No | None | Standard field |
| `currency` | `String` | No | None | Standard field |
| `amount` | `Double` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Standard field |
| `productInfo` | `String` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Standard field |
| `instructorId` | `String` | No | @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) | Standard field |

### `PaymentCallbackRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `status` | `String` | No | None | Standard field |
| `txnid` | `String` | No | None | Standard field |
| `amount` | `String` | No | None | Standard field |
| `productinfo` | `String` | No | None | Standard field |
| `firstname` | `String` | No | None | Standard field |
| `email` | `String` | No | None | RFC 5322 Email format |
| `hash` | `String` | No | None | Standard field |
| `mihpayid` | `String` | No | None | Standard field |
| `key` | `String` | No | None | Standard field |
| `additionalCharges` | `String` | No | None | Standard field |

### `PaymentVerifyRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `txnId` | `String` | No | None | Standard field |

### `PaymentLinkCreateRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `merchantId` | `String` | No | None | Standard field |
| `accessToken` | `String` | No | None | Standard field |
| `payload` | `PaymentLinkRequest` | No | None | Standard field |

### `PayUConsentCheckoutRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `key` | `String` | No | None | Standard field |
| `txnid` | `String` | No | None | Standard field |
| `amount` | `String` | No | None | Standard field |
| `productinfo` | `String` | No | None | Standard field |
| `firstname` | `String` | No | None | Standard field |
| `lastname` | `String` | No | None | Standard field |
| `email` | `String` | No | None | RFC 5322 Email format |
| `phone` | `String` | No | None | 6-12 digits regex |
| `surl` | `String` | No | None | Standard field |
| `furl` | `String` | No | None | Standard field |
| `address1` | `String` | No | None | Standard field |
| `address2` | `String` | No | None | Standard field |
| `city` | `String` | No | None | Standard field |
| `state` | `String` | No | None | Standard field |
| `country` | `String` | No | None | Standard field |
| `zipcode` | `String` | No | None | Standard field |
| `udf1` | `String` | No | None | Standard field |
| `udf2` | `String` | No | None | Standard field |
| `udf3` | `String` | No | None | Standard field |
| `udf4` | `String` | No | None | Standard field |
| `udf5` | `String` | No | None | Standard field |
| `api_version` | `String` | No | None | Standard field |
| `si` | `String` | No | None | Standard field |
| `si_details` | `String` | No | None | Standard field |

### `RefundRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `txnId` | `String` | No | None | Standard field |
| `refundRequestId` | `String` | No | None | Standard field |
| `amount` | `Double` | No | None | Standard field |
| `currency` | `String` | No | None | Standard field |
| `reason` | `String` | No | None | Standard field |

### `CourseCreateRequest` (payment-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `String` | No | None | Standard field |
| `instructorName` | `String` | No | None | Standard field |
| `amount` | `Double` | No | None | Standard field |
| `title` | `String` | No | None | Standard field |

### `CreateReviewRequest` (review-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `rating` | `Integer` | **YES** | @NotNull(message = "Rating is required")<br>@Min(value = 1, message = "Rating must be at least 1")<br>@Max(value = 5, message = "Rating must be at most 5") | Standard field |
| `comment` | `String` | No | @Size(max = 2000, message = "Comment must not exceed 2000 characters") | Standard field |

### `UpdateReviewRequest` (review-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `rating` | `Integer` | **YES** | @NotNull(message = "Rating is required")<br>@Min(value = 1, message = "Rating must be at least 1")<br>@Max(value = 5, message = "Rating must be at most 5") | Standard field |
| `comment` | `String` | No | @Size(max = 2000, message = "Comment must not exceed 2000 characters") | Standard field |

### `EmailChangeRequestDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `newEmail` | `String` | **YES** | @NotBlank(message = "New email must not be blank")<br>@Email(message = "New email must be a valid email address") | RFC 5322 Email format |
| `password` | `String` | No | None | Minimum 8 characters |
| `reAuthOtpSessionId` | `String` | No | None | Standard field |

### `VerifyOldEmailDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID must not be blank") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP must not be blank") | Standard field |

### `VerifyNewEmailDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID must not be blank") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP must not be blank") | Standard field |

### `ResendEmailChangeOtpDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |
| `target` | `String` | No | None | Standard field |

### `InstructorApplyRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `subject` | `String` | No | @JsonAlias({"subject", "contentType"}) | Standard field |
| `specialization` | `String` | No | None | Standard field |
| `experience` | `String` | No | None | Standard field |
| `bio` | `String` | No | None | Standard field |
| `phone` | `String` | No | None | 6-12 digits regex |
| `linkedinUrl` | `String` | No | @JsonAlias({"linkedinUrl", "linkedIn"}) | Standard field |
| `websiteUrl` | `String` | No | @JsonAlias({"websiteUrl", "website"}) | Standard field |
| `bankAccountNumber` | `String` | No | None | Standard field |
| `bankIfsc` | `String` | No | None | Standard field |
| `bankName` | `String` | No | None | Standard field |
| `panNumber` | `String` | No | None | Standard field |
| `additionalNotes` | `String` | No | None | Standard field |

### `UpdateUserProfileRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `firstName` | `String` | No | @Size(min = 1, max = 50, message = "First name must be between 1 and 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s]+$", message = "First name can only contain letters and spaces") | Standard field |
| `lastName` | `String` | No | @Size(min = 1, max = 50, message = "Last name must be between 1 and 50 characters")<br>@Pattern(regexp = "^[a-zA-Z\\s]+$", message = "Last name can only contain letters and spaces") | Standard field |
| `email` | `String` | No | @Email(message = "Invalid email format") | RFC 5322 Email format |
| `mobile` | `String` | No | @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "Invalid phone number format") | 6-12 digits regex |
| `countryCode` | `String` | No | None | Standard field |
| `dob` | `String` | No | @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2}$", message = "Date of birth must be in YYYY-MM-DD format") | Standard field |
| `profilePhoto` | `String` | No | None | Standard field |
| `coverPhoto` | `String` | No | None | Standard field |
| `city` | `String` | No | @Size(max = 100, message = "City must not exceed 100 characters") | Standard field |
| `state` | `String` | No | @Size(max = 100, message = "State must not exceed 100 characters") | Standard field |
| `country` | `String` | No | @Size(max = 100, message = "Country must not exceed 100 characters") | Standard field |
| `preferredLanguage` | `String` | No | None | Standard field |
| `organization` | `String` | No | @Size(max = 200, message = "Organization must not exceed 200 characters") | Standard field |
| `skills` | `String` | No | @Size(max = 500, message = "Skills must not exceed 500 characters") | Standard field |
| `fieldOfStudy` | `String` | No | @Size(max = 200, message = "Field of study must not exceed 200 characters") | Standard field |
| `highestQualification` | `String` | No | @Size(max = 200, message = "Highest qualification must not exceed 200 characters") | Standard field |
| `gender` | `String` | No | None | Standard field |

### `PasswordChangeDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `oldPassword` | `String` | **YES** | @NotBlank(message = "Old password is required.") | Minimum 8 characters |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required.") | Minimum 8 characters |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required.") | Minimum 8 characters |

### `VerifyPasswordOtpDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | **YES** | @NotBlank(message = "Session ID is required.") | Standard field |
| `otp` | `String` | **YES** | @NotBlank(message = "OTP is required.") | Standard field |

### `ResendPasswordOtpDto` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `sessionId` | `String` | No | @JsonAlias({"otpSessionId"}) | Standard field |
| `otpSessionId` | `String` | No | None | Standard field |

### `RegisterRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | **YES** | @NotBlank(message = "Email is required")<br>@Email(message = "Please provide a valid email address") | RFC 5322 Email format |
| `password` | `String` | **YES** | @NotBlank(message = "Password is required")<br>@Size(min = 8, message = "Password must be at least 8 characters") | Minimum 8 characters |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required") | Minimum 8 characters |
| `firstName` | `String` | **YES** | @NotBlank(message = "First name is required") | Standard field |
| `lastName` | `String` | **YES** | @NotBlank(message = "Last name is required") | Standard field |
| `mobileNumber` | `String` | No | @JsonAlias({"mobileNumber", "mobile"})<br>@Pattern(regexp = "^\\d{6,12}$", message = "Mobile number must be 6-12 digits") | 6-12 digits regex |
| `countryCode` | `String` | No | None | Standard field |
| `dob` | `String` | No | None | Standard field |
| `profilePhoto` | `String` | No | None | Standard field |
| `city` | `String` | No | None | Standard field |
| `state` | `String` | No | None | Standard field |
| `country` | `String` | No | None | Standard field |
| `preferredLanguage` | `String` | No | None | Standard field |
| `organization` | `String` | No | None | Standard field |
| `skills` | `Object` | No | None | Standard field |
| `fieldOfStudy` | `String` | No | None | Standard field |
| `highestQualification` | `String` | No | None | Standard field |

### `ResendRegistrationOtpRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `otpSessionId` | `String` | **YES** | @NotBlank(message = "OTP session is required") | Standard field |

### `ChangeRegistrationEmailRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `otpSessionId` | `String` | **YES** | @NotBlank(message = "OTP session is required") | Standard field |
| `email` | `String` | **YES** | @NotBlank(message = "Email is required")<br>@Email(message = "Please provide a valid email address") | RFC 5322 Email format |

### `com.user.register.dto.unified.VerifyOtpRequest` (user-service)

*DTO structure is dynamically validated or generic map payload.*

### `LoginRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | No | None | RFC 5322 Email format |
| `password` | `String` | No | None | Minimum 8 characters |

### `RequestOtpRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `email` | `String` | **YES** | @NotBlank(message = "Email is required")<br>@Email(message = "Please provide a valid email address") | RFC 5322 Email format |

### `ResetPasswordRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `resetToken` | `String` | No | None | Standard field |
| `newPassword` | `String` | No | None | Minimum 8 characters |
| `confirmPassword` | `String` | No | None | Minimum 8 characters |

### `ChangePasswordRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `currentPassword` | `String` | **YES** | @NotBlank(message = "Current password is required") | Minimum 8 characters |
| `newPassword` | `String` | **YES** | @NotBlank(message = "New password is required")<br>@Size(min = 8, message = "Password must be at least 8 characters") | Minimum 8 characters |
| `confirmPassword` | `String` | **YES** | @NotBlank(message = "Confirm password is required") | Minimum 8 characters |

### `com.user.register.dto.SwitchRoleRequest` (user-service)

*DTO structure is dynamically validated or generic map payload.*

### `SocialLoginRequest` (user-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `provider` | `String` | No | None | Standard field |
| `email` | `String` | No | None | RFC 5322 Email format |
| `firstName` | `String` | No | None | Standard field |
| `lastName` | `String` | No | None | Standard field |
| `profilePhoto` | `String` | No | None | Standard field |
| `providerId` | `String` | No | None | Standard field |
| `token` | `String` | No | None | Standard field |

### `WishlistCreateRequest` (wishlist-service)

| Field Name | Data Type | Required? | Bean Validation Annotations | Constraints Description |
|---|---|---|---|---|
| `courseId` | `Long` | **YES** | @NotNull(message = "Course ID is required") | Standard field |
| `instructorId` | `String` | **YES** | @NotBlank(message = "Instructor ID is required") | Standard field |


