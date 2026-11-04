# 04 — Path Variables & Query Parameters Audit

**Total Path Parameters Discovered:** 276  
**Total Query Parameters Discovered:** 103  

---

## 1. Path Parameters (`@PathVariable`) Specifications

Path parameters identify specific resources in the REST hierarchy. All path parameters are required by definition in RESTful routing.

| # | Service | Method | Route | Path Variable | Data Type | Required | Concrete Example |
|---|---|---|---|---|---|---|---|
| 1 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}` | `{bannerId}` | `Long` | **YES** | `1` |
| 2 | **admin-service** | `PUT` | `/api/v1/admin/banners/{bannerId}` | `{bannerId}` | `Long` | **YES** | `1` |
| 3 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}` | `{bannerId}` | `Long` | **YES** | `1` |
| 4 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}/status` | `{bannerId}` | `Long` | **YES** | `1` |
| 5 | **admin-service** | `DELETE` | `/api/v1/admin/banners/{bannerId}` | `{bannerId}` | `Long` | **YES** | `1` |
| 6 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}/analytics` | `{bannerId}` | `Long` | **YES** | `1` |
| 7 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/restore` | `{bannerId}` | `Long` | **YES** | `1` |
| 8 | **admin-service** | `GET` | `/api/v1/admin/banners/target/{targetType}` | `{targetType}` | `String` | **YES** | `sample-value` |
| 9 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/conversion` | `{bannerId}` | `Long` | **YES** | `1` |
| 10 | **admin-service** | `GET` | `/api/v1/admin/courses/{courseId}` | `{courseId}` | `Long` | **YES** | `1` |
| 11 | **admin-service** | `GET` | `/api/v1/admin/content/{courseId}` | `{courseId}` | `Long` | **YES** | `1` |
| 12 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/approve` | `{courseId}` | `Long` | **YES** | `1` |
| 13 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/reject` | `{courseId}` | `Long` | **YES** | `1` |
| 14 | **admin-service** | `DELETE` | `/api/v1/admin/courses/{courseId}` | `{courseId}` | `Long` | **YES** | `1` |
| 15 | **admin-service** | `POST` | `/api/v1/admin/courses/{courseId}/sections` | `{courseId}` | `Long` | **YES** | `1` |
| 16 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}` | `{sectionId}` | `Long` | **YES** | `1` |
| 17 | **admin-service** | `POST` | `/api/v1/admin/sections/{sectionId}/lectures` | `{sectionId}` | `Long` | **YES** | `1` |
| 18 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/approve` | `{sectionId}` | `Long` | **YES** | `1` |
| 19 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/approve` | `{lectureId}` | `Long` | **YES** | `1` |
| 20 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/reject` | `{sectionId}` | `Long` | **YES** | `1` |
| 21 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/reject` | `{lectureId}` | `Long` | **YES** | `1` |
| 22 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}` | `{sectionId}` | `Long` | **YES** | `1` |
| 23 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}` | `{lectureId}` | `Long` | **YES** | `1` |
| 24 | **admin-service** | `GET` | `/api/v1/admin/instructors/{instructorId}/courses` | `{instructorId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 25 | **admin-service** | `GET` | `/api/v1/admin/email/change-request/{sessionId}` | `{sessionId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 26 | **admin-service** | `GET` | `/api/v1/admin/orders/{id}` | `{id}` | `String` | **YES** | `sample-value` |
| 27 | **admin-service** | `PUT` | `/api/v1/admin/orders/{id}/status` | `{id}` | `String` | **YES** | `sample-value` |
| 28 | **admin-service** | `POST` | `/api/v1/admin/orders/{id}/refund` | `{id}` | `String` | **YES** | `sample-value` |
| 29 | **admin-service** | `GET` | `/api/v1/admin/payments/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 30 | **admin-service** | `DELETE` | `/api/v1/admin/reviews/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 31 | **admin-service** | `GET` | `/api/v1/admin/users/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 32 | **admin-service** | `PUT` | `/api/v1/admin/users/{id}/status` | `{id}` | `UUID` | **YES** | `sample-value` |
| 33 | **admin-service** | `DELETE` | `/api/v1/admin/users/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 34 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications/status/{status}` | `{status}` | `String` | **YES** | `sample-value` |
| 35 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/approve` | `{applicationId}` | `UUID` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 36 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `{applicationId}` | `UUID` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 37 | **admin-service** | `DELETE` | `/api/v1/admin/instructors/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 38 | **admin-service** | `PUT` | `/api/v1/admin/testimonials/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 39 | **admin-service** | `DELETE` | `/api/v1/admin/testimonials/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 40 | **admin-service** | `PATCH` | `/api/v1/admin/site-settings/{key}` | `{key}` | `String` | **YES** | `sample-value` |
| 41 | **admin-service** | `PUT` | `/api/v1/admin/seo/{pageKey}` | `{pageKey}` | `String` | **YES** | `sample-value` |
| 42 | **admin-service** | `DELETE` | `/api/v1/admin/media/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 43 | **admin-service** | `GET` | `/api/v1/admin/landing-page/revisions/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 44 | **admin-service** | `POST` | `/api/v1/admin/landing-page/revisions/{id}/restore` | `{id}` | `UUID` | **YES** | `sample-value` |
| 45 | **admin-service** | `PUT` | `/api/v1/admin/navigation/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 46 | **admin-service** | `DELETE` | `/api/v1/admin/navigation/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 47 | **admin-service** | `GET` | `/api/v1/public/seo/{pageKey}` | `{pageKey}` | `String` | **YES** | `sample-value` |
| 48 | **admin-service** | `GET` | `/api/v1/public/media/{fileName}` | `{fileName}` | `String` | **YES** | `sample-value` |
| 49 | **admin-service** | `PUT` | `/api/v1/admin/landing-page/sections/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 50 | **admin-service** | `DELETE` | `/api/v1/admin/landing-page/sections/{id}` | `{id}` | `UUID` | **YES** | `sample-value` |
| 51 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/sections/{id}/visibility` | `{id}` | `UUID` | **YES** | `sample-value` |
| 52 | **cart-service** | `DELETE` | `/api/v1/cart/{courseId}` | `{courseId}` | `Long` | **YES** | `1` |
| 53 | **cart-service** | `GET` | `/api/v1/cart/internal/{userId}` | `{userId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 54 | **cart-service** | `DELETE` | `/api/v1/cart/internal/{userId}` | `{userId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 55 | **coupon-service** | `GET` | `/api/v1/coupons/{couponId}` | `{couponId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 56 | **coupon-service** | `GET` | `/api/v1/coupons/validate/{code}` | `{code}` | `String` | **YES** | `sample-value` |
| 57 | **coupon-service** | `PUT` | `/api/v1/coupons/{couponId}` | `{couponId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 58 | **coupon-service** | `DELETE` | `/api/v1/coupons/{couponId}` | `{couponId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 59 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/activate` | `{couponId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 60 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/deactivate` | `{couponId}` | `String` | **YES** | `fd1bb69f-4fb0-467f-8f19-a8afafedbcdd` |
| 61 | **course-service** | `PUT` | `/api/v1/assignments/{assignmentId}` | `{assignmentId}` | `Long` | **YES** | `1` |
| 62 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}` | `{assignmentId}` | `Long` | **YES** | `1` |
| 63 | **course-service** | `DELETE` | `/api/v1/assignments/{assignmentId}` | `{assignmentId}` | `Long` | **YES** | `1` |
| 64 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/publish` | `{assignmentId}` | `Long` | **YES** | `1` |
| 65 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/unpublish` | `{assignmentId}` | `Long` | **YES** | `1` |
| 66 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}` | `{courseId}` | `Long` | **YES** | `1` |
| 67 | **course-service** | `GET` | `/api/v1/assignments/section/{sectionId}` | `{sectionId}` | `Long` | **YES** | `1` |
| 68 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}/published` | `{courseId}` | `Long` | **YES** | `1` |
| 69 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission` | `{assignmentId}` | `Long` | **YES** | `1` |
| 70 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission/submit` | `{assignmentId}` | `Long` | **YES** | `1` |
| 71 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submission` | `{assignmentId}` | `Long` | **YES** | `1` |
| 72 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/result` | `{assignmentId}` | `Long` | **YES** | `1` |
| 73 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submissions` | `{assignmentId}` | `Long` | **YES** | `1` |
| 74 | **course-service** | `GET` | `/api/v1/assignments/submissions/{submissionId}` | `{submissionId}` | `Long` | **YES** | `1` |
| 75 | **course-service** | `PATCH` | `/api/v1/assignments/submissions/{submissionId}/grade` | `{submissionId}` | `Long` | **YES** | `1` |
| 76 | **course-service** | `GET` | `/api/v1/admin/banners/{id}` | `{id}` | `Long` | **YES** | `1` |
| 77 | **course-service** | `PUT` | `/api/v1/admin/banners/{id}` | `{id}` | `Long` | **YES** | `1` |
| 78 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}` | `{id}` | `Long` | **YES** | `1` |
| 79 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}/status` | `{id}` | `Long` | **YES** | `1` |
| 80 | **course-service** | `DELETE` | `/api/v1/admin/banners/{id}` | `{id}` | `Long` | **YES** | `1` |


---

## 2. Query Parameters (`@RequestParam`) Specifications

Query parameters are utilized for pagination, filtering, searching, sorting, and optional resource flags.

| # | Service | Method | Route | Query Parameter | Data Type | Required | Default Value |
|---|---|---|---|---|---|---|---|
| 1 | **admin-service** | `POST` | `/api/v1/admin/banners/upload-image` | `file` | `MultipartFile` | **YES** | - |
| 2 | **admin-service** | `POST` | `/api/v1/admin/banners/upload-image` | `imageType` | `String` | **YES** | `desktop` |
| 3 | **admin-service** | `POST` | `/api/v1/admin/banners/validate-image` | `file` | `MultipartFile` | **YES** | - |
| 4 | **admin-service** | `GET` | `/api/v1/admin/profile/photo` | `photo` | `MultipartFile` | No | - |
| 5 | **admin-service** | `GET` | `/api/v1/admin/profile/photo` | `file` | `MultipartFile` | No | - |
| 6 | **admin-service** | `GET` | `/api/v1/admin/profile/cover-photo` | `coverPhoto` | `MultipartFile` | No | - |
| 7 | **admin-service** | `GET` | `/api/v1/admin/profile/cover-photo` | `file` | `MultipartFile` | No | - |
| 8 | **admin-service** | `PUT` | `/api/v1/admin/orders/{id}/status` | `status` | `String` | **YES** | - |
| 9 | **admin-service** | `GET` | `/api/v1/admin/users` | `page` | `int` | **YES** | - |
| 10 | **admin-service** | `GET` | `/api/v1/admin/users` | `size` | `int` | **YES** | - |
| 11 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications` | `status` | `String` | No | - |
| 12 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications` | `page` | `int` | **YES** | - |
| 13 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications` | `size` | `int` | **YES** | - |
| 14 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications/status/{status}` | `page` | `int` | **YES** | - |
| 15 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications/status/{status}` | `size` | `int` | **YES** | - |
| 16 | **admin-service** | `POST` | `/api/v1/admin/media/upload` | `file` | `MultipartFile` | **YES** | - |
| 17 | **admin-service** | `POST` | `/api/v1/admin/media/upload` | `altText` | `String` | No | - |
| 18 | **admin-service** | `GET` | `/api/v1/admin/media` | `page` | `int` | **YES** | `0` |
| 19 | **admin-service** | `GET` | `/api/v1/admin/media` | `size` | `int` | **YES** | `20` |
| 20 | **admin-service** | `POST` | `/api/v1/admin/landing-page/hero/image` | `file` | `MultipartFile` | **YES** | - |
| 21 | **admin-service** | `POST` | `/api/v1/admin/landing-page/hero/image` | `imageType` | `String` | **YES** | `background` |
| 22 | **admin-service** | `GET` | `/api/v1/public/banners` | `position` | `String` | **YES** | `home` |
| 23 | **course-service** | `POST` | `/api/v1/admin/banners/upload-image` | `file` | `MultipartFile` | **YES** | - |
| 24 | **course-service** | `POST` | `/api/v1/admin/banners/upload-image` | `imageType` | `String` | **YES** | `desktop` |
| 25 | **course-service** | `POST` | `/api/v1/admin/banners/validate-image` | `file` | `MultipartFile` | **YES** | - |
| 26 | **course-service** | `GET` | `/api/v1/courses/list` | `search` | `String` | No | - |
| 27 | **course-service** | `GET` | `/api/v1/courses/list` | `category` | `String` | No | - |
| 28 | **course-service** | `GET` | `/api/v1/courses/list` | `level` | `String` | No | - |
| 29 | **course-service** | `GET` | `/api/v1/courses/list` | `language` | `String` | No | - |
| 30 | **course-service** | `GET` | `/api/v1/courses/list` | `minPrice` | `BigDecimal` | No | - |
| 31 | **course-service** | `GET` | `/api/v1/courses/list` | `maxPrice` | `BigDecimal` | No | - |
| 32 | **course-service** | `GET` | `/api/v1/courses/list` | `premium` | `Boolean` | No | - |
| 33 | **course-service** | `GET` | `/api/v1/courses/list` | `free` | `Boolean` | No | - |
| 34 | **course-service** | `GET` | `/api/v1/courses/list` | `paid` | `Boolean` | No | - |
| 35 | **course-service** | `GET` | `/api/v1/courses/list` | `sort` | `String` | No | - |
| 36 | **course-service** | `GET` | `/api/v1/courses/list` | `page` | `Integer` | No | - |
| 37 | **course-service** | `GET` | `/api/v1/courses/list` | `size` | `Integer` | No | - |
| 38 | **course-service** | `GET` | `/api/v1/courses/featured` | `limit` | `int` | **YES** | - |
| 39 | **course-service** | `GET` | `/api/v1/courses/trending` | `page` | `int` | **YES** | - |
| 40 | **course-service** | `GET` | `/api/v1/courses/trending` | `size` | `int` | **YES** | - |
| 41 | **course-service** | `GET` | `/api/v1/courses/trending` | `category` | `String` | No | - |
| 42 | **course-service** | `GET` | `/api/v1/courses/trending` | `level` | `String` | No | - |
| 43 | **course-service** | `POST` | `/api/v1/courses/{courseId}/impressions` | `source` | `String` | **YES** | - |
| 44 | **course-service** | `GET` | `/api/v1/courses/suggestions` | `q` | `String` | No | - |
| 45 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/upload` | `file` | `MultipartFile` | **YES** | - |
| 46 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/upload` | `type` | `String` | **YES** | - |
| 47 | **notification-service** | `GET` | `/api/v1/security/verify-activity` | `token` | `String` | **YES** | - |
| 48 | **notification-service** | `POST` | `/api/v1/security/confirm-activity` | `token` | `String` | **YES** | - |
| 49 | **notification-service** | `POST` | `/api/v1/security/confirm-activity` | `device` | `String` | No | `Verified Device` |
| 50 | **notification-service** | `POST` | `/api/v1/security/confirm-activity` | `os` | `String` | No | `Secure OS` |
| 51 | **notification-service** | `POST` | `/api/v1/security/report-compromised` | `token` | `String` | **YES** | - |
| 52 | **notification-service** | `GET` | `/api/v1/templates` | `page` | `int` | **YES** | - |
| 53 | **notification-service** | `GET` | `/api/v1/templates` | `size` | `int` | **YES** | - |
| 54 | **notification-service** | `GET` | `/api/v1/templates` | `channel` | `String` | No | - |
| 55 | **notification-service** | `GET` | `/api/v1/templates` | `active` | `Boolean` | No | - |
| 56 | **order-service** | `PUT` | `/api/v1/orders/{orderId}/status` | `status` | `String` | **YES** | - |
| 57 | **payment-service** | `POST` | `/api/v1/payments/callback/success` | `params` | `String>` | **YES** | - |
| 58 | **payment-service** | `POST` | `/api/v1/payments/callback/failure` | `params` | `String>` | **YES** | - |
| 59 | **payment-service** | `POST` | `/api/v1/payments/payu/verify` | `var1` | `String` | **YES** | - |
| 60 | **payment-service** | `POST` | `/api/v1/payments/payu/check-payment` | `var1` | `String` | **YES** | - |
| 61 | **payment-service** | `POST` | `/api/v1/payments/payu/tdr` | `var1` | `String` | **YES** | - |
| 62 | **payment-service** | `POST` | `/api/v1/payments/payu/transaction-details` | `var1` | `String` | **YES** | - |
| 63 | **payment-service** | `POST` | `/api/v1/payments/payu/transaction-details` | `var2` | `String` | **YES** | - |
| 64 | **user-service** | `GET` | `/api/v1/admin/instructors/applications` | `status` | `String` | No | - |
| 65 | **user-service** | `GET` | `/api/v1/admin/instructors/applications` | `page` | `int` | **YES** | - |
| 66 | **user-service** | `GET` | `/api/v1/admin/instructors/applications` | `size` | `int` | **YES** | - |
| 67 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `reason` | `String` | No | - |
| 68 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/request-info` | `info` | `String` | No | - |
| 69 | **user-service** | `POST` | `/api/v1/instructors/applications/documents/{docType}` | `file` | `MultipartFile` | **YES** | - |
| 70 | **user-service** | `POST` | `/api/v1/instructors/applications` | `subject` | `String` | No | - |
| 71 | **user-service** | `POST` | `/api/v1/instructors/applications` | `contentType` | `String` | No | - |
| 72 | **user-service** | `POST` | `/api/v1/instructors/applications` | `specialization` | `String` | No | - |
| 73 | **user-service** | `POST` | `/api/v1/instructors/applications` | `experience` | `String` | No | - |
| 74 | **user-service** | `POST` | `/api/v1/instructors/applications` | `bio` | `String` | No | - |
| 75 | **user-service** | `POST` | `/api/v1/instructors/applications` | `phone` | `String` | No | - |
| 76 | **user-service** | `POST` | `/api/v1/instructors/applications` | `linkedIn` | `String` | No | - |
| 77 | **user-service** | `POST` | `/api/v1/instructors/applications` | `linkedinUrl` | `String` | No | - |
| 78 | **user-service** | `POST` | `/api/v1/instructors/applications` | `website` | `String` | No | - |
| 79 | **user-service** | `POST` | `/api/v1/instructors/applications` | `websiteUrl` | `String` | No | - |
| 80 | **user-service** | `GET` | `/api/v1/instructors/profile/photo` | `file` | `MultipartFile` | No | - |

