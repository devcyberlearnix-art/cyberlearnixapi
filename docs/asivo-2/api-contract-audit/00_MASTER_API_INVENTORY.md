# 00 — Asivo LMS Master API Inventory & Cross-Tier Traceability Matrix

**Generated Date:** November 2026  
**Backend Scope:** All 12 Microservices + Spring Cloud Gateway (`C:\Users\SHIVASAI\OneDrive\Desktop\LMS`)  
**Frontend Scope:** React UI Client Modules (`C:\Users\SHIVASAI\OneDrive\Desktop\FD_LMS\UI`)  
**Total Discovered Backend Endpoints:** 478  
**Total Unique Frontend Endpoints:** 299  

---

## 1. Executive Traceability Overview

```mermaid
pie title Endpoint Coverage & Connectivity
    "Backend & Frontend Connected" : 294
    "Backend Microservice Only (Admin/Internal/Utility)" : 184
    "Frontend Edge Case / Alias Endpoints" : 5
```

| Dimension | Metric | Authoritative Finding |
|---|---|---|
| **Total Backend Controller Endpoints** | **478** | Audited across 91 Controller classes in 12 microservices. |
| **Gateway-Accessible Endpoints** | **470** | Mapped via predicates and filters in Spring Cloud Gateway. |
| **Unique Frontend Endpoints** | **299** | Extracted from `src/api/*.js` client modules. |
| **Fully Connected Cross-Tier Endpoints** | **294** | 98.3% of UI endpoints are backed by authoritative backend controllers. |
| **Frontend Gaps / Edge-Case Aliases** | **5** | Singular/plural paths, quantity update omission, legacy settings paths. |
| **Backend-Only APIs** | **184** | Advanced admin reporting, batch jobs, webhook listeners, internal Feign APIs. |

---

## 2. Microservice Ownership & Gateway Routes

| Microservice | Gateway Route Prefix | Internal Port | Host Port | Audited Controller Endpoints |
|---|---|---|---|---|
| **API Gateway** | `/api/sessions/**`, `/actuator/**` | `8080` | `8079` | 8 |
| **User Service** | `/api/v1/auth/**`, `/api/v1/users/**`, `/api/v1/instructors/applications/**` | `8091` | `8091` | 69 |
| **Admin Service** | `/api/v1/admin/**` | `8087` | `8087` | 126 |
| **Course Service** | `/api/v1/courses/**`, `/api/v1/banners/**`, `/api/v1/admin/banners/**` | `8083` | `8083` | 144 |
| **Instructor Service** | `/api/v1/instructors/**` | `8088` | `8088` | 19 |
| **Cart Service** | `/api/v1/cart/**` | `8081` | `8081` | 11 |
| **Coupon Service** | `/api/v1/coupons/**` | `8082` | `8082` | 15 |
| **Order Service** | `/api/v1/orders/**` | `8084` | `8084` | 9 |
| **Payment Service** | `/api/v1/payments/**`, `/test/**` | `8085` | `8085` | 25 |
| **Review Service** | `/api/v1/reviews/**`, `/api/v1/admin/reviews/**` | `8089` | `8089` | 12 |
| **Wishlist Service** | `/api/v1/wishlist/**` | `8090` | `8090` | 7 |
| **Notification Service** | `/api/v1/notifications/**`, `/api/v1/users/me/notifications` | `8093` | `8093` | 41 |

---

## 3. Complete Discovered Backend API Inventory

| # | Microservice | HTTP Method | Gateway Path | Controller & Method | Gateway Accessible? | Frontend Status |
|---|---|---|---|---|---|---|
| 1 | **admin-service** | `POST` | `/api/v1/admin/banners` | `AdminBannerController.createBanner` | YES | CONNECTED |
| 2 | **admin-service** | `GET` | `/api/v1/admin/banners` | `AdminBannerController.getAllBanners` | YES | BACKEND-ONLY |
| 3 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.getBannerById` | YES | CONNECTED |
| 4 | **admin-service** | `PUT` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.updateBanner` | YES | BACKEND-ONLY |
| 5 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.partialUpdateBanner` | YES | BACKEND-ONLY |
| 6 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}/status` | `AdminBannerController.updateBannerStatus` | YES | CONNECTED |
| 7 | **admin-service** | `PATCH` | `/api/v1/admin/banners/reorder` | `AdminBannerController.reorderBanners` | YES | CONNECTED |
| 8 | **admin-service** | `DELETE` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.deleteBanner` | YES | BACKEND-ONLY |
| 9 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}/analytics` | `AdminBannerController.getBannerAnalytics` | YES | CONNECTED |
| 10 | **admin-service** | `POST` | `/api/v1/admin/banners/upload-image` | `AdminBannerController.uploadBannerImage` | YES | CONNECTED |
| 11 | **admin-service** | `POST` | `/api/v1/admin/banners/validate-image` | `AdminBannerController.validateBannerImage` | YES | CONNECTED |
| 12 | **admin-service** | `GET` | `/api/v1/admin/banners/deleted` | `AdminBannerController.getDeletedBanners` | YES | CONNECTED |
| 13 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/restore` | `AdminBannerController.restoreBanner` | YES | CONNECTED |
| 14 | **admin-service** | `GET` | `/api/v1/admin/banners/target/{targetType}` | `AdminBannerController.getActiveBannersByTargetType` | YES | CONNECTED |
| 15 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/conversion` | `AdminBannerController.trackBannerConversion` | YES | CONNECTED |
| 16 | **admin-service** | `POST` | `/api/v1/admin/register` | `AdminController.register` | YES | CONNECTED |
| 17 | **admin-service** | `POST` | `/api/v1/admin/login` | `AdminController.login` | YES | CONNECTED |
| 18 | **admin-service** | `POST` | `/api/v1/admin/login/otp/request` | `AdminController.requestLoginOtp` | YES | CONNECTED |
| 19 | **admin-service** | `POST` | `/api/v1/admin/login/otp/verify` | `AdminController.verifyLoginOtp` | YES | CONNECTED |
| 20 | **admin-service** | `POST` | `/api/v1/admin/login/otp/resend` | `AdminController.resendLoginOtp` | YES | CONNECTED |
| 21 | **admin-service** | `POST` | `/api/v1/admin/password/forgot` | `AdminController.forgotPassword` | YES | CONNECTED |
| 22 | **admin-service** | `POST` | `/api/v1/admin/password/verify-otp` | `AdminController.verifyPasswordOtp` | YES | CONNECTED |
| 23 | **admin-service** | `POST` | `/api/v1/admin/password/otp/resend` | `AdminController.resendPasswordOtp` | YES | CONNECTED |
| 24 | **admin-service** | `POST` | `/api/v1/admin/password/reset` | `AdminController.resetPassword` | YES | CONNECTED |
| 25 | **admin-service** | `GET` | `/api/v1/admin/profile` | `AdminController.updateProfile` | YES | CONNECTED |
| 26 | **admin-service** | `GET` | `/api/v1/admin/profile` | `AdminController.getProfile` | YES | BACKEND-ONLY |
| 27 | **admin-service** | `GET` | `/api/v1/admin/profile/photo` | `AdminController.uploadProfilePhoto` | YES | BACKEND-ONLY |
| 28 | **admin-service** | `DELETE` | `/api/v1/admin/profile/photo` | `AdminController.deleteProfilePhoto` | YES | BACKEND-ONLY |
| 29 | **admin-service** | `GET` | `/api/v1/admin/profile/cover-photo` | `AdminController.uploadCoverPhoto` | YES | BACKEND-ONLY |
| 30 | **admin-service** | `DELETE` | `/api/v1/admin/profile/cover-photo` | `AdminController.deleteCoverPhoto` | YES | BACKEND-ONLY |
| 31 | **admin-service** | `GET` | `/api/v1/admin/courses` | `AdminCourseController.getAllCourses` | YES | CONNECTED |
| 32 | **admin-service** | `GET` | `/api/v1/admin/courses/{courseId}` | `AdminCourseController.getCourseById` | YES | CONNECTED |
| 33 | **admin-service** | `GET` | `/api/v1/admin/content/{courseId}` | `AdminCourseController.getCourseContent` | YES | CONNECTED |
| 34 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/approve` | `AdminCourseController.approveCourse` | YES | CONNECTED |
| 35 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/reject` | `AdminCourseController.rejectCourse` | YES | CONNECTED |
| 36 | **admin-service** | `DELETE` | `/api/v1/admin/courses/{courseId}` | `AdminCourseController.deleteCourse` | YES | BACKEND-ONLY |
| 37 | **admin-service** | `POST` | `/api/v1/admin/courses/{courseId}/sections` | `AdminCourseController.createSection` | YES | CONNECTED |
| 38 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}` | `AdminCourseController.deleteSection` | YES | CONNECTED |
| 39 | **admin-service** | `POST` | `/api/v1/admin/sections/{sectionId}/lectures` | `AdminCourseController.createLecture` | YES | CONNECTED |
| 40 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/approve` | `AdminCourseController.approveLecture` | YES | CONNECTED |
| 41 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/reject` | `AdminCourseController.rejectLecture` | YES | CONNECTED |
| 42 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}` | `AdminCourseController.deleteLecture` | YES | BACKEND-ONLY |
| 43 | **admin-service** | `GET` | `/api/v1/admin/instructors/{instructorId}/courses` | `AdminCourseController.getCoursesByInstructor` | YES | CONNECTED |
| 44 | **admin-service** | `POST` | `/api/v1/admin/email/change-request` | `AdminEmailChangeController.initiateEmailChange` | YES | CONNECTED |
| 45 | **admin-service** | `POST` | `/api/v1/admin/email/verify-old` | `AdminEmailChangeController.verifyOldEmail` | YES | CONNECTED |
| 46 | **admin-service** | `POST` | `/api/v1/admin/email/verify-new` | `AdminEmailChangeController.verifyNewEmail` | YES | CONNECTED |
| 47 | **admin-service** | `POST` | `/api/v1/admin/email/resend-otp` | `AdminEmailChangeController.resendEmailChangeOtp` | YES | CONNECTED |
| 48 | **admin-service** | `GET` | `/api/v1/admin/email/change-request/{sessionId}` | `AdminEmailChangeController.getEmailChangeSession` | YES | CONNECTED |
| 49 | **admin-service** | `GET` | `/api/v1/admin/orders` | `AdminOrderController.getAllOrders` | YES | CONNECTED |
| 50 | **admin-service** | `GET` | `/api/v1/admin/orders/{id}` | `AdminOrderController.getOrderById` | YES | CONNECTED |
| 51 | **admin-service** | `PUT` | `/api/v1/admin/orders/{id}/status` | `AdminOrderController.updateOrderStatus` | YES | CONNECTED |
| 52 | **admin-service** | `POST` | `/api/v1/admin/orders/{id}/refund` | `AdminOrderController.processRefund` | YES | CONNECTED |
| 53 | **admin-service** | `POST` | `/api/v1/admin/change-password` | `AdminPasswordChangeController.initiatePasswordChange` | YES | CONNECTED |
| 54 | **admin-service** | `POST` | `/api/v1/admin/change-password/verify-otp` | `AdminPasswordChangeController.verifyPasswordOtp` | YES | CONNECTED |
| 55 | **admin-service** | `POST` | `/api/v1/admin/change-password/resend-otp` | `AdminPasswordChangeController.resendPasswordOtp` | YES | CONNECTED |
| 56 | **admin-service** | `GET` | `/api/v1/admin/payments` | `AdminPaymentController.getAllPayments` | YES | CONNECTED |
| 57 | **admin-service** | `GET` | `/api/v1/admin/payments/{id}` | `AdminPaymentController.getPaymentById` | YES | CONNECTED |
| 58 | **admin-service** | `GET` | `/api/v1/admin/reports/users` | `AdminReportController.getUsersReport` | YES | CONNECTED |
| 59 | **admin-service** | `GET` | `/api/v1/admin/reports/courses` | `AdminReportController.getCoursesReport` | YES | CONNECTED |
| 60 | **admin-service** | `GET` | `/api/v1/admin/reports/revenue` | `AdminReportController.getRevenueReport` | YES | CONNECTED |
| 61 | **admin-service** | `GET` | `/api/v1/admin/reports/orders` | `AdminReportController.getOrdersReport` | YES | CONNECTED |
| 62 | **admin-service** | `PUT` | `/api/v1/admin/settings/platform` | `AdminReportController.updatePlatform` | YES | CONNECTED |
| 63 | **admin-service** | `PUT` | `/api/v1/admin/settings/payment` | `AdminReportController.updatePayment` | YES | CONNECTED |
| 64 | **admin-service** | `PUT` | `/api/v1/admin/settings/notifications` | `AdminReportController.updateNotifications` | YES | CONNECTED |
| 65 | **admin-service** | `GET` | `/api/v1/admin/reviews` | `AdminReviewController.getAllReviews` | YES | CONNECTED |
| 66 | **admin-service** | `DELETE` | `/api/v1/admin/reviews/{id}` | `AdminReviewController.deleteReview` | YES | CONNECTED |
| 67 | **admin-service** | `GET` | `/api/v1/admin/users` | `AdminUserController.getAllUsers` | YES | CONNECTED |
| 68 | **admin-service** | `GET` | `/api/v1/admin/users/{id}` | `AdminUserController.getUserById` | YES | CONNECTED |
| 69 | **admin-service** | `PUT` | `/api/v1/admin/users/{id}/status` | `AdminUserController.updateUserStatus` | YES | CONNECTED |
| 70 | **admin-service** | `DELETE` | `/api/v1/admin/users/{id}` | `AdminUserController.deleteUser` | YES | BACKEND-ONLY |
| 71 | **admin-service** | `GET` | `/api/v1/admin/instructors` | `AdminUserController.getAllInstructors` | YES | BACKEND-ONLY |
| 72 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications` | `AdminUserController.getAllInstructorApplicationsDetailed` | YES | CONNECTED |
| 73 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications/status/{status}` | `AdminUserController.getInstructorApplicationsByStatusLegacy` | YES | CONNECTED |
| 74 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/approve` | `AdminUserController.approveInstructorApplicationByApplicationId` | YES | CONNECTED |
| 75 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `AdminUserController.rejectInstructorApplicationByApplicationId` | YES | CONNECTED |
| 76 | **admin-service** | `DELETE` | `/api/v1/admin/instructors/{id}` | `AdminUserController.deleteInstructor` | YES | BACKEND-ONLY |
| 77 | **admin-service** | `GET` | `/api/v1/admin/testimonials` | `CmsAuxiliaryAdminController.getTestimonials` | YES | CONNECTED |
| 78 | **admin-service** | `POST` | `/api/v1/admin/testimonials` | `CmsAuxiliaryAdminController.createTestimonial` | YES | BACKEND-ONLY |
| 79 | **admin-service** | `PUT` | `/api/v1/admin/testimonials/{id}` | `CmsAuxiliaryAdminController.updateTestimonial` | YES | CONNECTED |
| 80 | **admin-service** | `DELETE` | `/api/v1/admin/testimonials/{id}` | `CmsAuxiliaryAdminController.deleteTestimonial` | YES | BACKEND-ONLY |
| 81 | **admin-service** | `GET` | `/api/v1/admin/website-stats` | `CmsAuxiliaryAdminController.getStatistics` | YES | CONNECTED |
| 82 | **admin-service** | `PUT` | `/api/v1/admin/website-stats` | `CmsAuxiliaryAdminController.updateStatistics` | YES | BACKEND-ONLY |
| 83 | **admin-service** | `GET` | `/api/v1/admin/footer` | `CmsAuxiliaryAdminController.getFooter` | YES | CONNECTED |
| 84 | **admin-service** | `PUT` | `/api/v1/admin/footer` | `CmsAuxiliaryAdminController.updateFooter` | YES | BACKEND-ONLY |
| 85 | **admin-service** | `GET` | `/api/v1/admin/site-settings` | `CmsAuxiliaryAdminController.getSiteSettings` | YES | CONNECTED |
| 86 | **admin-service** | `PUT` | `/api/v1/admin/site-settings` | `CmsAuxiliaryAdminController.updateSiteSettings` | YES | BACKEND-ONLY |
| 87 | **admin-service** | `PATCH` | `/api/v1/admin/site-settings/{key}` | `CmsAuxiliaryAdminController.updateSetting` | YES | CONNECTED |
| 88 | **admin-service** | `GET` | `/api/v1/admin/seo` | `CmsAuxiliaryAdminController.getSeoMetadata` | YES | CONNECTED |
| 89 | **admin-service** | `PUT` | `/api/v1/admin/seo/{pageKey}` | `CmsAuxiliaryAdminController.updateSeoMetadata` | YES | CONNECTED |
| 90 | **admin-service** | `POST` | `/api/v1/admin/media/upload` | `CmsAuxiliaryAdminController.uploadMedia` | YES | CONNECTED |
| 91 | **admin-service** | `GET` | `/api/v1/admin/media` | `CmsAuxiliaryAdminController.getMediaLibrary` | YES | BACKEND-ONLY |
| 92 | **admin-service** | `DELETE` | `/api/v1/admin/media/{id}` | `CmsAuxiliaryAdminController.deleteMedia` | YES | CONNECTED |
| 93 | **admin-service** | `GET` | `/api/v1/admin/landing-page/hero` | `CmsHeroAdminController.getHero` | YES | CONNECTED |
| 94 | **admin-service** | `PUT` | `/api/v1/admin/landing-page/hero` | `CmsHeroAdminController.updateHero` | YES | BACKEND-ONLY |
| 95 | **admin-service** | `POST` | `/api/v1/admin/landing-page/hero/image` | `CmsHeroAdminController.uploadHeroImage` | YES | CONNECTED |
| 96 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/hero/status` | `CmsHeroAdminController.setHeroVisibility` | YES | CONNECTED |
| 97 | **admin-service** | `GET` | `/api/v1/admin/landing-page` | `CmsLandingPageAdminController.getDraft` | YES | BACKEND-ONLY |
| 98 | **admin-service** | `PUT` | `/api/v1/admin/landing-page` | `CmsLandingPageAdminController.updateDraft` | YES | BACKEND-ONLY |
| 99 | **admin-service** | `POST` | `/api/v1/admin/landing-page/publish` | `CmsLandingPageAdminController.publishPage` | YES | CONNECTED |
| 100 | **admin-service** | `POST` | `/api/v1/admin/landing-page/unpublish` | `CmsLandingPageAdminController.unpublishPage` | YES | CONNECTED |
| 101 | **admin-service** | `GET` | `/api/v1/admin/landing-page/preview` | `CmsLandingPageAdminController.getPreview` | YES | CONNECTED |
| 102 | **admin-service** | `GET` | `/api/v1/admin/landing-page/revisions` | `CmsLandingPageAdminController.getRevisions` | YES | CONNECTED |
| 103 | **admin-service** | `GET` | `/api/v1/admin/landing-page/revisions/{id}` | `CmsLandingPageAdminController.getRevision` | YES | CONNECTED |
| 104 | **admin-service** | `POST` | `/api/v1/admin/landing-page/revisions/{id}/restore` | `CmsLandingPageAdminController.restoreRevision` | YES | CONNECTED |
| 105 | **admin-service** | `GET` | `/api/v1/admin/navigation` | `CmsNavigationAdminController.getNavigation` | YES | CONNECTED |
| 106 | **admin-service** | `POST` | `/api/v1/admin/navigation` | `CmsNavigationAdminController.createNavItem` | YES | BACKEND-ONLY |
| 107 | **admin-service** | `PUT` | `/api/v1/admin/navigation/{id}` | `CmsNavigationAdminController.updateNavItem` | YES | CONNECTED |
| 108 | **admin-service** | `DELETE` | `/api/v1/admin/navigation/{id}` | `CmsNavigationAdminController.deleteNavItem` | YES | BACKEND-ONLY |
| 109 | **admin-service** | `PATCH` | `/api/v1/admin/navigation/reorder` | `CmsNavigationAdminController.reorderNavItems` | YES | CONNECTED |
| 110 | **admin-service** | `GET` | `/api/v1/public/landing-page` | `CmsPublicController.getLandingPage` | YES | CONNECTED |
| 111 | **admin-service** | `GET` | `/api/v1/public/landing-page/hero` | `CmsPublicController.getHero` | YES | BACKEND-ONLY |
| 112 | **admin-service** | `GET` | `/api/v1/public/navigation` | `CmsPublicController.getNavigation` | YES | CONNECTED |
| 113 | **admin-service** | `GET` | `/api/v1/public/landing-page/sections` | `CmsPublicController.getSections` | YES | BACKEND-ONLY |
| 114 | **admin-service** | `GET` | `/api/v1/public/site-settings` | `CmsPublicController.getSiteSettings` | YES | CONNECTED |
| 115 | **admin-service** | `GET` | `/api/v1/public/banners` | `CmsPublicController.getPublicBanners` | YES | BACKEND-ONLY |
| 116 | **admin-service** | `GET` | `/api/v1/public/seo/{pageKey}` | `CmsPublicController.getSeoMetadata` | YES | CONNECTED |
| 117 | **admin-service** | `GET` | `/api/v1/public/testimonials` | `CmsPublicController.getTestimonials` | YES | CONNECTED |
| 118 | **admin-service** | `GET` | `/api/v1/public/website-stats` | `CmsPublicController.getWebsiteStats` | YES | CONNECTED |
| 119 | **admin-service** | `GET` | `/api/v1/public/footer` | `CmsPublicController.getFooter` | YES | CONNECTED |
| 120 | **admin-service** | `GET` | `/api/v1/public/media/{fileName}` | `CmsPublicController.getMedia` | YES | BACKEND-ONLY |
| 121 | **admin-service** | `GET` | `/api/v1/admin/landing-page/sections` | `CmsSectionAdminController.getSections` | YES | CONNECTED |
| 122 | **admin-service** | `POST` | `/api/v1/admin/landing-page/sections` | `CmsSectionAdminController.createSection` | YES | BACKEND-ONLY |
| 123 | **admin-service** | `PUT` | `/api/v1/admin/landing-page/sections/{id}` | `CmsSectionAdminController.updateSection` | YES | CONNECTED |
| 124 | **admin-service** | `DELETE` | `/api/v1/admin/landing-page/sections/{id}` | `CmsSectionAdminController.deleteSection` | YES | BACKEND-ONLY |
| 125 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/sections/reorder` | `CmsSectionAdminController.reorderSections` | YES | CONNECTED |
| 126 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/sections/{id}/visibility` | `CmsSectionAdminController.toggleSectionVisibility` | YES | CONNECTED |
| 127 | **cart-service** | `POST` | `/api/v1/cart` | `CartController.addToCart` | YES | CONNECTED |
| 128 | **cart-service** | `GET` | `/api/v1/cart` | `CartController.getCart` | YES | BACKEND-ONLY |
| 129 | **cart-service** | `GET` | `/api/v1/cart/summary` | `CartController.getCartSummary` | YES | CONNECTED |
| 130 | **cart-service** | `PUT` | `/api/v1/cart/coupon` | `CartController.applyCoupon` | YES | CONNECTED |
| 131 | **cart-service** | `DELETE` | `/api/v1/cart/coupon` | `CartController.removeCoupon` | YES | BACKEND-ONLY |
| 132 | **cart-service** | `DELETE` | `/api/v1/cart/{courseId}` | `CartController.removeCourse` | YES | CONNECTED |
| 133 | **cart-service** | `DELETE` | `/api/v1/cart` | `CartController.clearCart` | YES | BACKEND-ONLY |
| 134 | **cart-service** | `POST` | `/api/v1/cart/checkout` | `CartController.checkout` | YES | CONNECTED |
| 135 | **cart-service** | `GET` | `/api/v1/cart/internal/{userId}` | `CartController.getCartInternal` | YES | BACKEND-ONLY |
| 136 | **cart-service** | `DELETE` | `/api/v1/cart/internal/{userId}` | `CartController.clearCartInternal` | YES | BACKEND-ONLY |
| 137 | **cart-service** | `POST` | `/api/v1/cart/internal/add` | `CartController.addToCartInternal` | YES | BACKEND-ONLY |
| 138 | **coupon-service** | `POST` | `/api/v1/coupons` | `CouponController.create` | YES | CONNECTED |
| 139 | **coupon-service** | `POST` | `/api/v1/coupons/bulk` | `CouponController.bulk` | YES | CONNECTED |
| 140 | **coupon-service** | `GET` | `/api/v1/coupons` | `CouponController.getAll` | YES | BACKEND-ONLY |
| 141 | **coupon-service** | `GET` | `/api/v1/coupons/{couponId}` | `CouponController.getDetails` | YES | CONNECTED |
| 142 | **coupon-service** | `GET` | `/api/v1/coupons/validate/{code}` | `CouponController.validateByCode` | YES | CONNECTED |
| 143 | **coupon-service** | `PUT` | `/api/v1/coupons/{couponId}` | `CouponController.update` | YES | BACKEND-ONLY |
| 144 | **coupon-service** | `DELETE` | `/api/v1/coupons/{couponId}` | `CouponController.delete` | YES | BACKEND-ONLY |
| 145 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/activate` | `CouponController.activate` | YES | CONNECTED |
| 146 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/deactivate` | `CouponController.deactivate` | YES | CONNECTED |
| 147 | **coupon-service** | `GET` | `/api/v1/coupons/my` | `CouponController.getMyCoupons` | YES | CONNECTED |
| 148 | **coupon-service** | `GET` | `/api/v1/coupons/campaigns` | `CouponController.getCampaigns` | YES | CONNECTED |
| 149 | **coupon-service** | `POST` | `/api/v1/coupons/validate` | `CouponController.validate` | YES | BACKEND-ONLY |
| 150 | **coupon-service** | `POST` | `/api/v1/coupons/best-discount` | `CouponController.bestDiscount` | YES | CONNECTED |
| 151 | **coupon-service** | `POST` | `/api/v1/coupons/redeem` | `CouponController.redeem` | YES | CONNECTED |
| 152 | **coupon-service** | `POST` | `/api/v1/coupons/assign-user` | `CouponController.assign` | YES | CONNECTED |
| 153 | **course-service** | `POST` | `/api/v1/assignments` | `AssignmentController.createAssignment` | YES | CONNECTED |
| 154 | **course-service** | `PUT` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.updateAssignment` | YES | BACKEND-ONLY |
| 155 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.getAssignment` | YES | BACKEND-ONLY |
| 156 | **course-service** | `DELETE` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.deleteAssignment` | YES | BACKEND-ONLY |
| 157 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/publish` | `AssignmentController.publishAssignment` | YES | BACKEND-ONLY |
| 158 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/unpublish` | `AssignmentController.unpublishAssignment` | YES | BACKEND-ONLY |
| 159 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}` | `AssignmentController.getAssignmentsByCourse` | YES | CONNECTED |
| 160 | **course-service** | `GET` | `/api/v1/assignments/section/{sectionId}` | `AssignmentController.getAssignmentsBySection` | YES | BACKEND-ONLY |
| 161 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}/published` | `AssignmentController.getPublishedAssignmentsByCourse` | YES | CONNECTED |
| 162 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission` | `AssignmentController.createOrUpdateSubmission` | YES | CONNECTED |
| 163 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission/submit` | `AssignmentController.submitAssignment` | YES | CONNECTED |
| 164 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submission` | `AssignmentController.getSubmission` | YES | BACKEND-ONLY |
| 165 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/result` | `AssignmentController.getSubmissionResult` | YES | BACKEND-ONLY |
| 166 | **course-service** | `GET` | `/api/v1/assignments/student/submissions` | `AssignmentController.getSubmissionsByStudent` | YES | BACKEND-ONLY |
| 167 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submissions` | `AssignmentController.getSubmissionsByAssignment` | YES | BACKEND-ONLY |
| 168 | **course-service** | `GET` | `/api/v1/assignments/submissions/{submissionId}` | `AssignmentController.getSubmissionById` | YES | BACKEND-ONLY |
| 169 | **course-service** | `PATCH` | `/api/v1/assignments/submissions/{submissionId}/grade` | `AssignmentController.gradeSubmission` | YES | CONNECTED |
| 170 | **course-service** | `POST` | `/api/v1/admin/banners` | `BannerController.createBanner` | YES | BACKEND-ONLY |
| 171 | **course-service** | `POST` | `/api/v1/admin/banners/upload-image` | `BannerController.uploadBannerImage` | YES | BACKEND-ONLY |
| 172 | **course-service** | `POST` | `/api/v1/admin/banners/validate-image` | `BannerController.validateBannerImage` | YES | BACKEND-ONLY |
| 173 | **course-service** | `GET` | `/api/v1/admin/banners` | `BannerController.getAllBanners` | YES | BACKEND-ONLY |
| 174 | **course-service** | `GET` | `/api/v1/admin/banners/deleted` | `BannerController.getDeletedBanners` | YES | BACKEND-ONLY |
| 175 | **course-service** | `GET` | `/api/v1/admin/banners/{id}` | `BannerController.getBannerById` | YES | BACKEND-ONLY |
| 176 | **course-service** | `PUT` | `/api/v1/admin/banners/{id}` | `BannerController.updateBanner` | YES | BACKEND-ONLY |
| 177 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}` | `BannerController.partialUpdateBanner` | YES | BACKEND-ONLY |
| 178 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}/status` | `BannerController.updateBannerStatus` | YES | BACKEND-ONLY |
| 179 | **course-service** | `PATCH` | `/api/v1/admin/banners/reorder` | `BannerController.reorderBanners` | YES | BACKEND-ONLY |
| 180 | **course-service** | `DELETE` | `/api/v1/admin/banners/{id}` | `BannerController.deleteBanner` | YES | BACKEND-ONLY |
| 181 | **course-service** | `POST` | `/api/v1/admin/banners/{id}/restore` | `BannerController.restoreBanner` | YES | BACKEND-ONLY |
| 182 | **course-service** | `GET` | `/api/v1/admin/banners/{id}/analytics` | `BannerController.getBannerAnalytics` | YES | BACKEND-ONLY |
| 183 | **course-service** | `GET` | `/api/v1/certificates/courses/{courseId}` | `CertificateController.getCourseCertificate` | YES | CONNECTED |
| 184 | **course-service** | `GET` | `/api/v1/certificates/{certificateId}` | `CertificateController.getCertificateById` | YES | BACKEND-ONLY |
| 185 | **course-service** | `GET` | `/api/v1/certificates/my` | `CertificateController.getMyCertificates` | YES | CONNECTED |
| 186 | **course-service** | `GET` | `/api/v1/certificates/verify/{verificationCode}` | `CertificateController.verifyCertificate` | YES | CONNECTED |
| 187 | **course-service** | `GET` | `/api/v1/certificates/admin/courses/{courseId}` | `CertificateController.getCertificatesByCourse` | YES | BACKEND-ONLY |
| 188 | **course-service** | `PATCH` | `/api/v1/certificates/admin/{certificateId}/revoke` | `CertificateController.revokeCertificate` | YES | BACKEND-ONLY |
| 189 | **course-service** | `POST` | `/api/v1/upload/video` | `CloudinaryController.uploadVideo` | YES | CONNECTED |
| 190 | **course-service** | `POST` | `/api/v1/upload/admin/banners/upload-image` | `CloudinaryController.uploadBannerImage` | YES | CONNECTED |
| 191 | **course-service** | `GET` | `/api/v1/courses/{courseId}/content` | `CourseContentController.getCourseContent` | YES | CONNECTED |
| 192 | **course-service** | `GET` | `/api/v1/courses/lectures/{lectureId}/learn` | `CourseContentController.getLectureDetail` | YES | CONNECTED |
| 193 | **course-service** | `POST` | `/api/v1/courses` | `CourseController.createCourse` | YES | BACKEND-ONLY |
| 194 | **course-service** | `GET` | `/api/v1/courses/list` | `CourseController.getCourseList` | YES | CONNECTED |
| 195 | **course-service** | `GET` | `/api/v1/courses/stats` | `CourseController.getCourseStats` | YES | CONNECTED |
| 196 | **course-service** | `GET` | `/api/v1/courses/featured` | `CourseController.getFeaturedCourses` | YES | CONNECTED |
| 197 | **course-service** | `GET` | `/api/v1/courses/trending` | `CourseController.getTrendingCourses` | YES | CONNECTED |
| 198 | **course-service** | `POST` | `/api/v1/courses/{courseId}/impressions` | `CourseController.trackCourseImpression` | YES | CONNECTED |
| 199 | **course-service** | `GET` | `/api/v1/courses/{id}` | `CourseController.getCourse` | YES | BACKEND-ONLY |
| 200 | **course-service** | `PUT` | `/api/v1/courses/{id}` | `CourseController.updateCourse` | YES | BACKEND-ONLY |
| 201 | **course-service** | `PATCH` | `/api/v1/courses/{id}` | `CourseController.updateCoursePartial` | YES | BACKEND-ONLY |
| 202 | **course-service** | `PATCH` | `/api/v1/courses/{id}/status` | `CourseController.updateCourseStatus` | YES | BACKEND-ONLY |
| 203 | **course-service** | `DELETE` | `/api/v1/courses/{id}` | `CourseController.deleteCourse` | YES | BACKEND-ONLY |
| 204 | **course-service** | `GET` | `/api/v1/courses/{courseId}/students` | `CourseController.getStudents` | YES | CONNECTED |
| 205 | **course-service** | `POST` | `/api/v1/courses/{courseId}/enroll` | `CourseController.enroll` | YES | CONNECTED |
| 206 | **course-service** | `GET` | `/api/v1/courses/{courseId}/details` | `CourseDetailsController.getCourseDetails` | YES | CONNECTED |
| 207 | **course-service** | `GET` | `/api/v1/courses/{courseId}/faqs` | `CourseFAQController.getFAQs` | YES | CONNECTED |
| 208 | **course-service** | `POST` | `/api/v1/courses/{courseId}/faqs` | `CourseFAQController.createFAQ` | YES | BACKEND-ONLY |
| 209 | **course-service** | `PUT` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.updateFAQ` | YES | BACKEND-ONLY |
| 210 | **course-service** | `PATCH` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.updateFAQPartial` | YES | BACKEND-ONLY |
| 211 | **course-service** | `DELETE` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.deleteFAQ` | YES | BACKEND-ONLY |
| 212 | **course-service** | `GET` | `/api/v1/courses/{courseId}/materials` | `CourseMaterialsController.getMaterials` | YES | CONNECTED |
| 213 | **course-service** | `POST` | `/api/v1/courses/{courseId}/materials` | `CourseMaterialsController.createMaterial` | YES | BACKEND-ONLY |
| 214 | **course-service** | `PUT` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.updateMaterial` | YES | BACKEND-ONLY |
| 215 | **course-service** | `PATCH` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.updateMaterialPartial` | YES | BACKEND-ONLY |
| 216 | **course-service** | `DELETE` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.deleteMaterial` | YES | BACKEND-ONLY |
| 217 | **course-service** | `POST` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.createPreview` | YES | CONNECTED |
| 218 | **course-service** | `GET` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.getPreview` | YES | BACKEND-ONLY |
| 219 | **course-service** | `PATCH` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.updatePreview` | YES | BACKEND-ONLY |
| 220 | **course-service** | `GET` | `/api/v1/courses/{courseId}/requirements` | `CourseRequirementsController.getRequirements` | YES | CONNECTED |
| 221 | **course-service** | `POST` | `/api/v1/courses/{courseId}/requirements` | `CourseRequirementsController.createRequirement` | YES | BACKEND-ONLY |
| 222 | **course-service** | `PUT` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.updateRequirement` | YES | BACKEND-ONLY |
| 223 | **course-service** | `PATCH` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.updateRequirementPartial` | YES | BACKEND-ONLY |
| 224 | **course-service** | `DELETE` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.deleteRequirement` | YES | BACKEND-ONLY |
| 225 | **course-service** | `GET` | `/api/v1/courses/suggestions` | `CourseSearchController.getPredictions` | YES | BACKEND-ONLY |
| 226 | **course-service** | `GET` | `/api/v1/dashboard/student` | `DashboardController.getStudentDashboard` | YES | CONNECTED |
| 227 | **course-service** | `GET` | `/api/v1/dashboard/student/courses` | `DashboardController.getStudentCourses` | YES | CONNECTED |
| 228 | **course-service** | `GET` | `/api/v1/dashboard/student/courses/{courseId}` | `DashboardController.getCourseDashboard` | YES | BACKEND-ONLY |
| 229 | **course-service** | `POST` | `/api/v1/enrollments/internal/enroll` | `EnrollmentController.enrollStudentInternal` | YES | BACKEND-ONLY |
| 230 | **course-service** | `POST` | `/api/v1/enrollments/free/{courseId}` | `EnrollmentController.enrollStudentFree` | YES | BACKEND-ONLY |
| 231 | **course-service** | `POST` | `/api/v1/enrollments/{courseId}` | `EnrollmentController.enrollStudentDirect` | YES | BACKEND-ONLY |
| 232 | **course-service** | `GET` | `/api/v1/enrollments/check/{courseId}` | `EnrollmentController.checkEnrollment` | YES | CONNECTED |
| 233 | **course-service** | `GET` | `/api/v1/enrollments/users/{userId}` | `EnrollmentController.getEnrollmentsByUserId` | YES | BACKEND-ONLY |
| 234 | **course-service** | `GET` | `/api/v1/enrollments/course/{courseId}/students` | `EnrollmentController.getEnrolledStudentsByCourseId` | YES | BACKEND-ONLY |
| 235 | **course-service** | `GET` | `/api/v1/courses/{courseId}/outcomes` | `LearningOutcomesController.getOutcomes` | YES | CONNECTED |
| 236 | **course-service** | `POST` | `/api/v1/courses/{courseId}/outcomes` | `LearningOutcomesController.createOutcome` | YES | BACKEND-ONLY |
| 237 | **course-service** | `PUT` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.updateOutcome` | YES | BACKEND-ONLY |
| 238 | **course-service** | `PATCH` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.updateOutcomePartial` | YES | BACKEND-ONLY |
| 239 | **course-service** | `DELETE` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.deleteOutcome` | YES | BACKEND-ONLY |
| 240 | **course-service** | `POST` | `/api/v1/sections/{sectionId}/lectures` | `LectureController.createLecture` | YES | CONNECTED |
| 241 | **course-service** | `PATCH` | `/api/v1/sections/{sectionId}/lectures/{lectureId}` | `LectureController.updateLecture` | YES | CONNECTED |
| 242 | **course-service** | `DELETE` | `/api/v1/sections/{sectionId}/lectures/{lectureId}` | `LectureController.deleteLecture` | YES | BACKEND-ONLY |
| 243 | **course-service** | `GET` | `/api/v1/sections/{sectionId}/lectures` | `LectureController.getLectures` | YES | BACKEND-ONLY |
| 244 | **course-service** | `GET` | `/api/v1/sections/lectures/{lectureId}` | `LectureController.getLecture` | YES | BACKEND-ONLY |
| 245 | **course-service** | `POST` | `/api/v1/live-classes/{liveClassId}/attendance/join` | `LiveClassAttendanceController.joinLiveClass` | YES | CONNECTED |
| 246 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/attendance/leave` | `LiveClassAttendanceController.leaveLiveClass` | YES | CONNECTED |
| 247 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance/me` | `LiveClassAttendanceController.getMyAttendance` | YES | CONNECTED |
| 248 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance` | `LiveClassAttendanceController.getAttendanceByLiveClass` | YES | BACKEND-ONLY |
| 249 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance/summary` | `LiveClassAttendanceController.getAttendanceSummary` | YES | CONNECTED |
| 250 | **course-service** | `POST` | `/api/v1/live-classes` | `LiveClassController.createLiveClass` | YES | BACKEND-ONLY |
| 251 | **course-service** | `PUT` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.updateLiveClass` | YES | BACKEND-ONLY |
| 252 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.getLiveClassById` | YES | BACKEND-ONLY |
| 253 | **course-service** | `GET` | `/api/v1/live-classes/course/{courseId}` | `LiveClassController.getLiveClassesByCourse` | YES | CONNECTED |
| 254 | **course-service** | `GET` | `/api/v1/live-classes/section/{sectionId}` | `LiveClassController.getLiveClassesBySection` | YES | CONNECTED |
| 255 | **course-service** | `GET` | `/api/v1/live-classes/course/{courseId}/upcoming` | `LiveClassController.getUpcomingLiveClassesByCourse` | YES | CONNECTED |
| 256 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/start` | `LiveClassController.startLiveClass` | YES | CONNECTED |
| 257 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/complete` | `LiveClassController.completeLiveClass` | YES | CONNECTED |
| 258 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/cancel` | `LiveClassController.cancelLiveClass` | YES | CONNECTED |
| 259 | **course-service** | `DELETE` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.deleteLiveClass` | YES | BACKEND-ONLY |
| 260 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/join` | `LiveClassController.joinLiveClass` | YES | CONNECTED |
| 261 | **course-service** | `POST` | `/api/v1/progress/lectures/{lectureId}/start` | `ProgressController.startLecture` | YES | CONNECTED |
| 262 | **course-service** | `PATCH` | `/api/v1/progress/lectures/{lectureId}` | `ProgressController.updateProgress` | YES | BACKEND-ONLY |
| 263 | **course-service** | `PATCH` | `/api/v1/progress/lectures/{lectureId}/complete` | `ProgressController.completeLecture` | YES | CONNECTED |
| 264 | **course-service** | `GET` | `/api/v1/progress/lectures/{lectureId}` | `ProgressController.getLectureProgress` | YES | BACKEND-ONLY |
| 265 | **course-service** | `GET` | `/api/v1/progress/courses/{courseId}` | `ProgressController.getCourseProgress` | YES | CONNECTED |
| 266 | **course-service** | `GET` | `/api/v1/progress/courses/{courseId}/resume` | `ProgressController.resumeLearning` | YES | CONNECTED |
| 267 | **course-service** | `GET` | `/api/v1/banners` | `PublicBannerController.getActiveBanners` | YES | CONNECTED |
| 268 | **course-service** | `GET` | `/api/v1/banners/target/{targetType}` | `PublicBannerController.getActiveBannersByTargetType` | YES | CONNECTED |
| 269 | **course-service** | `POST` | `/api/v1/banners/{id}/impression` | `PublicBannerController.trackImpression` | YES | CONNECTED |
| 270 | **course-service** | `POST` | `/api/v1/banners/{id}/click` | `PublicBannerController.trackClick` | YES | CONNECTED |
| 271 | **course-service** | `POST` | `/api/v1/banners/{id}/conversion` | `PublicBannerController.trackConversion` | YES | BACKEND-ONLY |
| 272 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/student` | `QuizAttemptController.getStudentQuiz` | YES | CONNECTED |
| 273 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/student/questions` | `QuizAttemptController.getStudentQuizWithQuestions` | YES | CONNECTED |
| 274 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts` | `QuizAttemptController.startQuizAttempt` | YES | CONNECTED |
| 275 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts/current` | `QuizAttemptController.getCurrentAttempt` | YES | CONNECTED |
| 276 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/answers` | `QuizAttemptController.submitAnswer` | YES | CONNECTED |
| 277 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/submit` | `QuizAttemptController.submitQuizAttempt` | YES | CONNECTED |
| 278 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/result` | `QuizAttemptController.getAttemptResult` | YES | CONNECTED |
| 279 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts` | `QuizAttemptController.getStudentAttempts` | YES | BACKEND-ONLY |
| 280 | **course-service** | `POST` | `/api/v1/quizzes` | `QuizController.createQuiz` | YES | BACKEND-ONLY |
| 281 | **course-service** | `PUT` | `/api/v1/quizzes/{quizId}` | `QuizController.updateQuiz` | YES | BACKEND-ONLY |
| 282 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}` | `QuizController.getQuiz` | YES | BACKEND-ONLY |
| 283 | **course-service** | `DELETE` | `/api/v1/quizzes/{quizId}` | `QuizController.deleteQuiz` | YES | BACKEND-ONLY |
| 284 | **course-service** | `PATCH` | `/api/v1/quizzes/{quizId}/publish` | `QuizController.publishQuiz` | YES | CONNECTED |
| 285 | **course-service** | `PATCH` | `/api/v1/quizzes/{quizId}/unpublish` | `QuizController.unpublishQuiz` | YES | CONNECTED |
| 286 | **course-service** | `GET` | `/api/v1/quizzes/course/{courseId}` | `QuizController.getQuizzesByCourse` | YES | BACKEND-ONLY |
| 287 | **course-service** | `GET` | `/api/v1/quizzes/section/{sectionId}` | `QuizController.getQuizzesBySection` | YES | BACKEND-ONLY |
| 288 | **course-service** | `GET` | `/api/v1/quizzes/course/{courseId}/published` | `QuizController.getPublishedQuizzesByCourse` | YES | BACKEND-ONLY |
| 289 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/questions` | `QuizController.addQuestion` | YES | CONNECTED |
| 290 | **course-service** | `PUT` | `/api/v1/quizzes/questions/{questionId}` | `QuizController.updateQuestion` | YES | CONNECTED |
| 291 | **course-service** | `DELETE` | `/api/v1/quizzes/questions/{questionId}` | `QuizController.deleteQuestion` | YES | BACKEND-ONLY |
| 292 | **course-service** | `POST` | `/api/v1/courses/{courseId}/sections` | `SectionController.createSection` | YES | CONNECTED |
| 293 | **course-service** | `GET` | `/api/v1/courses/{courseId}/sections` | `SectionController.getSections` | YES | BACKEND-ONLY |
| 294 | **course-service** | `GET` | `/api/v1/courses/sections/{sectionId}` | `SectionController.getSection` | YES | CONNECTED |
| 295 | **course-service** | `PATCH` | `/api/v1/courses/sections/{sectionId}` | `SectionController.updateSection` | YES | BACKEND-ONLY |
| 296 | **course-service** | `DELETE` | `/api/v1/courses/sections/{sectionId}` | `SectionController.deleteSection` | YES | BACKEND-ONLY |
| 297 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/announcements` | `AnnouncementController.createAnnouncement` | YES | CONNECTED |
| 298 | **instructor-service** | `PATCH` | `/api/v1/instructors/{instructorId}/content/{contentId}/publish` | `ContentController.publishContent` | Internal / Direct | CONNECTED |
| 299 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses` | `CourseController.createCourse` | YES | BACKEND-ONLY |
| 300 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses` | `CourseController.getCoursesByInstructor` | YES | BACKEND-ONLY |
| 301 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.getCourseById` | YES | BACKEND-ONLY |
| 302 | **instructor-service** | `PUT` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.updateCourse` | YES | BACKEND-ONLY |
| 303 | **instructor-service** | `DELETE` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.deleteCourse` | YES | BACKEND-ONLY |
| 304 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/students/{studentId}` | `CourseController.getStudentProgress` | YES | CONNECTED |
| 305 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/grades` | `CourseController.assignOrUpdateGrade` | YES | CONNECTED |
| 306 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/grades` | `CourseController.getGradesByCourse` | YES | BACKEND-ONLY |
| 307 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/analytics` | `CourseController.getCourseAnalytics` | YES | CONNECTED |
| 308 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/messages` | `CourseMessageController.sendMessage` | YES | CONNECTED |
| 309 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/dashboard` | `DashboardController.getInstructorDashboard` | Internal / Direct | CONNECTED |
| 310 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/earnings` | `DashboardController.getInstructorEarnings` | Internal / Direct | CONNECTED |
| 311 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules` | `ModuleController.addModule` | YES | CONNECTED |
| 312 | **instructor-service** | `PUT` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/{moduleId}` | `ModuleController.updateModule` | YES | CONNECTED |
| 313 | **instructor-service** | `DELETE` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/{moduleId}` | `ModuleController.deleteModule` | YES | BACKEND-ONLY |
| 314 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/upload` | `ModuleController.uploadResource` | YES | CONNECTED |
| 315 | **instructor-service** | `GET` | `/api/v1/courses/{courseId}` | `PublicCourseController.getCourseById` | YES | BACKEND-ONLY |
| 316 | **notification-service** | `POST` | `/api/v1/admin/broadcast` | `AdminNotificationController.broadcast` | YES | CONNECTED |
| 317 | **notification-service** | `POST` | `/api/v1/admin/reprocess-dlq` | `AdminNotificationController.reprocessDlq` | YES | CONNECTED |
| 318 | **notification-service** | `GET` | `/api/v1/admin/system-health` | `AdminNotificationController.getSystemHealth` | YES | CONNECTED |
| 319 | **notification-service** | `PUT` | `/api/v1/admin/settings/notifications` | `AdminNotificationController.updateSettings` | YES | BACKEND-ONLY |
| 320 | **notification-service** | `POST` | `/api/v1/announcements` | `AnnouncementController.createAnnouncement` | Internal / Direct | BACKEND-ONLY |
| 321 | **notification-service** | `GET` | `/api/v1/announcements/course/{courseId}/detailed` | `AnnouncementController.getDetailedAnnouncements` | Internal / Direct | BACKEND-ONLY |
| 322 | **notification-service** | `POST` | `/api/v1/assignments/reminder` | `AssignmentReminderController.sendReminder` | YES | BACKEND-ONLY |
| 323 | **notification-service** | `POST` | `/api/v1/certificates/notify` | `CertificateNotifyController.notifyUsers` | YES | BACKEND-ONLY |
| 324 | **notification-service** | `POST` | `/api/v1/notifications/course/{courseId}` | `CourseNotificationController.notifyCourse` | YES | BACKEND-ONLY |
| 325 | **notification-service** | `POST` | `/api/v1/device-tokens` | `DeviceTokenController.registerDeviceToken` | YES | BACKEND-ONLY |
| 326 | **notification-service** | `POST` | `/api/v1/notifications/instructor/{instructorId}` | `InstructorNotificationController.notifyInstructor` | YES | BACKEND-ONLY |
| 327 | **notification-service** | `POST` | `/api/v1/live-class/reminder` | `LiveClassReminderController.sendReminder` | YES | BACKEND-ONLY |
| 328 | **notification-service** | `POST` | `/api/v1/notifications` | `NotificationController.createNotification` | YES | BACKEND-ONLY |
| 329 | **notification-service** | `POST` | `/api/v1/notifications/bulk` | `NotificationController.createBulkNotifications` | YES | BACKEND-ONLY |
| 330 | **notification-service** | `GET` | `/api/v1/notifications/{id}` | `NotificationController.getNotificationById` | YES | CONNECTED |
| 331 | **notification-service** | `GET` | `/api/v1/notifications` | `NotificationController.getAllNotifications` | YES | BACKEND-ONLY |
| 332 | **notification-service** | `GET` | `/api/v1/notifications/user/{userId}` | `NotificationController.getNotificationsByUserId` | YES | CONNECTED |
| 333 | **notification-service** | `GET` | `/api/v1/notifications/user/{userId}/combined` | `NotificationController.getCombinedUserNotifications` | YES | CONNECTED |
| 334 | **notification-service** | `PUT` | `/api/v1/notifications/{id}/read` | `NotificationController.markAsRead` | YES | CONNECTED |
| 335 | **notification-service** | `DELETE` | `/api/v1/notifications/{id}` | `NotificationController.deleteNotification` | YES | BACKEND-ONLY |
| 336 | **notification-service** | `POST` | `/api/v1/notifications/mark-all-read` | `NotificationController.markAllNotificationsRead` | YES | CONNECTED |
| 337 | **notification-service** | `PUT` | `/api/v1/notifications/mark-all-read` | `NotificationController.markAllNotificationsReadPut` | YES | BACKEND-ONLY |
| 338 | **notification-service** | `POST` | `/api/v1/notifications/{id}/retry` | `NotificationController.retryNotification` | YES | BACKEND-ONLY |
| 339 | **notification-service** | `GET` | `/api/v1/preferences` | `PreferenceController.getPreferences` | YES | CONNECTED |
| 340 | **notification-service** | `PUT` | `/api/v1/preferences` | `PreferenceController.updatePreferences` | YES | BACKEND-ONLY |
| 341 | **notification-service** | `POST` | `/api/v1/push/send` | `PushNotificationController.sendToUsers` | YES | BACKEND-ONLY |
| 342 | **notification-service** | `POST` | `/api/v1/push/topic` | `PushNotificationController.sendToTopic` | YES | BACKEND-ONLY |
| 343 | **notification-service** | `POST` | `/api/v1/push/broadcast` | `PushNotificationController.broadcast` | YES | BACKEND-ONLY |
| 344 | **notification-service** | `GET` | `/api/v1/security/verify-activity` | `SecurityVerificationController.verifyActivity` | YES | BACKEND-ONLY |
| 345 | **notification-service** | `POST` | `/api/v1/security/confirm-activity` | `SecurityVerificationController.confirmActivity` | YES | BACKEND-ONLY |
| 346 | **notification-service** | `POST` | `/api/v1/security/report-compromised` | `SecurityVerificationController.reportCompromised` | YES | BACKEND-ONLY |
| 347 | **notification-service** | `GET` | `/api/v1/system/health` | `SystemController.health` | YES | BACKEND-ONLY |
| 348 | **notification-service** | `POST` | `/api/v1/templates` | `TemplateController.createTemplate` | YES | BACKEND-ONLY |
| 349 | **notification-service** | `GET` | `/api/v1/templates` | `TemplateController.getTemplates` | YES | BACKEND-ONLY |
| 350 | **notification-service** | `PUT` | `/api/v1/templates/{id}` | `TemplateController.updateTemplate` | YES | BACKEND-ONLY |
| 351 | **notification-service** | `DELETE` | `/api/v1/templates/{id}` | `TemplateController.deleteTemplate` | YES | BACKEND-ONLY |
| 352 | **notification-service** | `GET` | `/api/v1/users/me/notifications` | `UserNotificationController.getMyNotifications` | YES | CONNECTED |
| 353 | **notification-service** | `GET` | `/api/v1/users/me/unread` | `UserNotificationController.getUnreadNotifications` | YES | CONNECTED |
| 354 | **notification-service** | `PUT` | `/api/v1/users/me/read/{id}` | `UserNotificationController.markAsRead` | YES | CONNECTED |
| 355 | **notification-service** | `PUT` | `/api/v1/users/me/read-all` | `UserNotificationController.markAllAsRead` | YES | CONNECTED |
| 356 | **notification-service** | `GET` | `/api/v1/users/me/count` | `UserNotificationController.getUnreadCount` | YES | CONNECTED |
| 357 | **order-service** | `POST` | `/api/v1/orders/create` | `OrderController.createOrder` | YES | CONNECTED |
| 358 | **order-service** | `GET` | `/api/v1/orders/{orderId}` | `OrderController.getOrder` | YES | CONNECTED |
| 359 | **order-service** | `GET` | `/api/v1/orders` | `OrderController.getAllOrders` | YES | BACKEND-ONLY |
| 360 | **order-service** | `GET` | `/api/v1/orders/admin` | `OrderController.getAllOrdersForAdmin` | YES | CONNECTED |
| 361 | **order-service** | `GET` | `/api/v1/orders/analytics` | `OrderController.getOrderAnalytics` | YES | BACKEND-ONLY |
| 362 | **order-service** | `GET` | `/api/v1/orders/user/{userId}` | `OrderController.getUserOrders` | YES | BACKEND-ONLY |
| 363 | **order-service** | `PUT` | `/api/v1/orders/{orderId}/status` | `OrderController.updateStatus` | YES | BACKEND-ONLY |
| 364 | **order-service** | `DELETE` | `/api/v1/orders/{orderId}/cancel` | `OrderController.cancelOrder` | YES | CONNECTED |
| 365 | **order-service** | `POST` | `/api/v1/orders/{orderId}/refund` | `OrderController.refund` | YES | BACKEND-ONLY |
| 366 | **payment-service** | `GET` | `/api/v1/payments` | `PaymentController.getAllPayments` | YES | BACKEND-ONLY |
| 367 | **payment-service** | `GET` | `/api/v1/payments/revenue` | `PaymentController.getRevenueReport` | YES | BACKEND-ONLY |
| 368 | **payment-service** | `POST` | `/api/v1/payments/create` | `PaymentController.createPayment` | YES | CONNECTED |
| 369 | **payment-service** | `POST` | `/api/v1/payments/create-and-pay` | `PaymentController.createAndPay` | YES | BACKEND-ONLY |
| 370 | **payment-service** | `GET` | `/api/v1/payments/checkout/{txnId}` | `PaymentController.checkoutByTxnId` | YES | BACKEND-ONLY |
| 371 | **payment-service** | `GET` | `/api/v1/payments/callback/success` | `PaymentController.successCallbackInfo` | YES | BACKEND-ONLY |
| 372 | **payment-service** | `GET` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallbackInfo` | YES | BACKEND-ONLY |
| 373 | **payment-service** | `POST` | `/api/v1/payments/callback/success` | `PaymentController.successCallback` | YES | BACKEND-ONLY |
| 374 | **payment-service** | `POST` | `/api/v1/payments/callback/success` | `PaymentController.successCallbackJson` | YES | BACKEND-ONLY |
| 375 | **payment-service** | `POST` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallback` | YES | BACKEND-ONLY |
| 376 | **payment-service** | `POST` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallbackJson` | YES | BACKEND-ONLY |
| 377 | **payment-service** | `POST` | `/api/v1/payments/verify` | `PaymentController.verifyPayment` | YES | CONNECTED |
| 378 | **payment-service** | `POST` | `/api/v1/payments/payu/verify` | `PaymentController.verifyPaymentGateway` | YES | BACKEND-ONLY |
| 379 | **payment-service** | `POST` | `/api/v1/payments/payu/check-payment` | `PaymentController.checkPaymentGateway` | YES | BACKEND-ONLY |
| 380 | **payment-service** | `POST` | `/api/v1/payments/payu/tdr` | `PaymentController.getTdrGateway` | YES | BACKEND-ONLY |
| 381 | **payment-service** | `POST` | `/api/v1/payments/payu/transaction-details` | `PaymentController.getTransactionDetailsGateway` | YES | BACKEND-ONLY |
| 382 | **payment-service** | `POST` | `/api/v1/payments/payu/payment-links` | `PaymentController.createPaymentLink` | YES | BACKEND-ONLY |
| 383 | **payment-service** | `POST` | `/api/v1/payments/payu/consent-checkout` | `PaymentController.payuConsentCheckout` | YES | BACKEND-ONLY |
| 384 | **payment-service** | `POST` | `/api/v1/payments/refund` | `PaymentController.initiateRefund` | YES | BACKEND-ONLY |
| 385 | **payment-service** | `GET` | `/api/v1/payments/instructor/{instructorId}/courses/{courseId}/payments` | `PaymentController.listCoursePaymentsForInstructor` | YES | BACKEND-ONLY |
| 386 | **payment-service** | `GET` | `/api/v1/payments/{txnId}/refund-status` | `PaymentController.getRefundStatus` | YES | BACKEND-ONLY |
| 387 | **payment-service** | `GET` | `/api/v1/payments/{txnId}/invoice-json` | `PaymentController.getInvoiceJson` | YES | CONNECTED |
| 388 | **payment-service** | `POST` | `/test/courses` | `TestCourseController.createCourse` | YES | BACKEND-ONLY |
| 389 | **payment-service** | `GET` | `/test/courses` | `TestCourseController.listCourses` | YES | BACKEND-ONLY |
| 390 | **payment-service** | `GET` | `/test/courses/{courseId}` | `TestCourseController.getCourse` | YES | BACKEND-ONLY |
| 391 | **review-service** | `GET` | `/api/v1/admin/reviews` | `AdminReviewController.getAllReviews` | YES | BACKEND-ONLY |
| 392 | **review-service** | `GET` | `/api/v1/admin/reviews/{reviewUuid}` | `AdminReviewController.getReviewById` | YES | BACKEND-ONLY |
| 393 | **review-service** | `PATCH` | `/api/v1/admin/reviews/{reviewUuid}/hide` | `AdminReviewController.hideReview` | YES | CONNECTED |
| 394 | **review-service** | `PATCH` | `/api/v1/admin/reviews/{reviewUuid}/unhide` | `AdminReviewController.unhideReview` | YES | CONNECTED |
| 395 | **review-service** | `DELETE` | `/api/v1/admin/reviews/{reviewUuid}` | `AdminReviewController.deleteReview` | YES | BACKEND-ONLY |
| 396 | **review-service** | `POST` | `/api/v1/reviews` | `ReviewController.createReview` | YES | CONNECTED |
| 397 | **review-service** | `PUT` | `/api/v1/reviews/{reviewId}` | `ReviewController.updateReview` | YES | CONNECTED |
| 398 | **review-service** | `DELETE` | `/api/v1/reviews/{reviewId}` | `ReviewController.deleteReview` | YES | BACKEND-ONLY |
| 399 | **review-service** | `GET` | `/api/v1/reviews/{reviewId}` | `ReviewController.getReviewById` | YES | BACKEND-ONLY |
| 400 | **review-service** | `GET` | `/api/v1/reviews/my/course/{courseId}` | `ReviewController.getMyReviewForCourse` | YES | CONNECTED |
| 401 | **review-service** | `GET` | `/api/v1/reviews/course/{courseId}` | `ReviewController.getCourseReviews` | YES | CONNECTED |
| 402 | **review-service** | `GET` | `/api/v1/reviews/course/{courseId}/summary` | `ReviewController.getCourseRatingSummary` | YES | CONNECTED |
| 403 | **user-service** | `GET` | `/api/v1/admin/instructors` | `AdminInstructorController.getAllInstructors` | YES | BACKEND-ONLY |
| 404 | **user-service** | `GET` | `/api/v1/admin/instructors/applications` | `AdminInstructorController.getAllInstructorApplications` | YES | BACKEND-ONLY |
| 405 | **user-service** | `GET` | `/api/v1/admin/instructors/applications/{applicationId}` | `AdminInstructorController.getApplicationById` | YES | BACKEND-ONLY |
| 406 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/approve` | `AdminInstructorController.approveInstructorApplication` | YES | BACKEND-ONLY |
| 407 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `AdminInstructorController.rejectInstructorApplication` | YES | BACKEND-ONLY |
| 408 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/request-info` | `AdminInstructorController.requestAdditionalInfo` | YES | CONNECTED |
| 409 | **user-service** | `GET` | `/api/v1/admin/instructors/applications/{applicationId}/documents/{docType}` | `AdminInstructorController.getApplicantDocument` | YES | BACKEND-ONLY |
| 410 | **user-service** | `POST` | `/api/v1/users/email/change-request` | `EmailChangeController.initiateEmailChange` | YES | CONNECTED |
| 411 | **user-service** | `POST` | `/api/v1/users/email/verify-old` | `EmailChangeController.verifyOldEmail` | YES | CONNECTED |
| 412 | **user-service** | `POST` | `/api/v1/users/email/verify-new` | `EmailChangeController.verifyNewEmail` | YES | CONNECTED |
| 413 | **user-service** | `POST` | `/api/v1/users/email/resend-otp` | `EmailChangeController.resendEmailChangeOtp` | YES | CONNECTED |
| 414 | **user-service** | `GET` | `/api/v1/users/email/change-request/{sessionId}` | `EmailChangeController.getEmailChangeSession` | YES | CONNECTED |
| 415 | **user-service** | `GET` | `/api/v1/instructors/subjects` | `InstructorController.getTeachingSubjects` | Internal / Direct | CONNECTED |
| 416 | **user-service** | `GET` | `/api/v1/instructors/applications/me` | `InstructorController.getApplicationStatus` | YES | CONNECTED |
| 417 | **user-service** | `POST` | `/api/v1/instructors/applications/draft` | `InstructorController.saveDraft` | YES | CONNECTED |
| 418 | **user-service** | `POST` | `/api/v1/instructors/applications/documents/{docType}` | `InstructorController.uploadDocument` | YES | CONNECTED |
| 419 | **user-service** | `DELETE` | `/api/v1/instructors/applications/documents/{docType}` | `InstructorController.removeDocument` | YES | BACKEND-ONLY |
| 420 | **user-service** | `POST` | `/api/v1/instructors/applications` | `InstructorController.applyForInstructor` | YES | BACKEND-ONLY |
| 421 | **user-service** | `POST` | `/api/v1/instructors/applications` | `InstructorController.applyForInstructorJson` | YES | BACKEND-ONLY |
| 422 | **user-service** | `GET` | `/api/v1/instructors/applications/{applicationId}/documents/{docType}` | `InstructorController.getDocument` | YES | CONNECTED |
| 423 | **user-service** | `GET` | `/api/v1/instructors/profile` | `InstructorProfileController.getMyInstructorProfile` | YES | BACKEND-ONLY |
| 424 | **user-service** | `GET` | `/api/v1/instructors/profile` | `InstructorProfileController.updateInstructorProfile` | YES | BACKEND-ONLY |
| 425 | **user-service** | `GET` | `/api/v1/instructors/profile/photo` | `InstructorProfileController.uploadInstructorPhoto` | YES | BACKEND-ONLY |
| 426 | **user-service** | `DELETE` | `/api/v1/instructors/profile/photo` | `InstructorProfileController.deleteInstructorPhoto` | YES | BACKEND-ONLY |
| 427 | **user-service** | `GET` | `/api/v1/instructors/profile/cover-photo` | `InstructorProfileController.uploadInstructorCoverPhoto` | YES | BACKEND-ONLY |
| 428 | **user-service** | `DELETE` | `/api/v1/instructors/profile/cover-photo` | `InstructorProfileController.deleteInstructorCoverPhoto` | YES | BACKEND-ONLY |
| 429 | **user-service** | `GET` | `/api/v1/instructors/{instructorId}/profile` | `InstructorProfileController.getInstructorProfile` | Internal / Direct | CONNECTED |
| 430 | **user-service** | `POST` | `/api/v1/users/change-password` | `PasswordChangeController.initiatePasswordChange` | YES | BACKEND-ONLY |
| 431 | **user-service** | `POST` | `/api/v1/users/change-password/verify-otp` | `PasswordChangeController.verifyPasswordOtp` | YES | BACKEND-ONLY |
| 432 | **user-service** | `POST` | `/api/v1/users/change-password/resend-otp` | `PasswordChangeController.resendPasswordOtp` | YES | BACKEND-ONLY |
| 433 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerJson` | YES | CONNECTED |
| 434 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerMultipart` | YES | BACKEND-ONLY |
| 435 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerFormUrlEncoded` | YES | BACKEND-ONLY |
| 436 | **user-service** | `POST` | `/api/v1/auth/register/resend-otp` | `RegistrationController.resendRegistrationOtp` | YES | CONNECTED |
| 437 | **user-service** | `PATCH` | `/api/v1/auth/register/email` | `RegistrationController.changeRegistrationEmail` | YES | CONNECTED |
| 438 | **user-service** | `POST` | `/api/v1/auth/verify-email` | `RegistrationController.verifyEmail` | YES | CONNECTED |
| 439 | **user-service** | `GET` | `/api/v1/users/me/sessions` | `SessionController.listSessions` | YES | CONNECTED |
| 440 | **user-service** | `DELETE` | `/api/v1/users/me/sessions/{id}` | `SessionController.logoutDevice` | YES | CONNECTED |
| 441 | **user-service** | `DELETE` | `/api/v1/users/me/sessions` | `SessionController.logoutAllSessions` | YES | BACKEND-ONLY |
| 442 | **user-service** | `POST` | `/api/v1/auth/login` | `UnifiedAuthenticationController.login` | YES | CONNECTED |
| 443 | **user-service** | `POST` | `/api/v1/auth/refresh` | `UnifiedAuthenticationController.refreshToken` | YES | CONNECTED |
| 444 | **user-service** | `POST` | `/api/v1/auth/logout` | `UnifiedAuthenticationController.logout` | YES | CONNECTED |
| 445 | **user-service** | `POST` | `/api/v1/auth/login/otp/request` | `UnifiedAuthenticationController.requestLoginOtp` | YES | CONNECTED |
| 446 | **user-service** | `POST` | `/api/v1/auth/login/otp/verify` | `UnifiedAuthenticationController.verifyLoginOtp` | YES | CONNECTED |
| 447 | **user-service** | `POST` | `/api/v1/auth/login/otp/resend` | `UnifiedAuthenticationController.resendLoginOtp` | YES | BACKEND-ONLY |
| 448 | **user-service** | `POST` | `/api/v1/auth/password/forgot` | `UnifiedAuthenticationController.forgotPassword` | YES | CONNECTED |
| 449 | **user-service** | `POST` | `/api/v1/auth/password/verify-otp` | `UnifiedAuthenticationController.verifyPasswordOtp` | YES | CONNECTED |
| 450 | **user-service** | `POST` | `/api/v1/auth/password/otp/resend` | `UnifiedAuthenticationController.resendPasswordOtp` | YES | CONNECTED |
| 451 | **user-service** | `POST` | `/api/v1/auth/password/reset` | `UnifiedAuthenticationController.resetPassword` | YES | CONNECTED |
| 452 | **user-service** | `POST` | `/api/v1/auth/change-password` | `UnifiedAuthenticationController.changePassword` | YES | CONNECTED |
| 453 | **user-service** | `POST` | `/api/v1/auth/switch-role` | `UnifiedAuthenticationController.switchRole` | YES | CONNECTED |
| 454 | **user-service** | `POST` | `/api/v1/auth/otp/resend` | `UnifiedAuthenticationController.resendOtpCommon` | YES | BACKEND-ONLY |
| 455 | **user-service** | `POST` | `/api/v1/auth/social-login` | `UnifiedAuthenticationController.socialLogin` | YES | CONNECTED |
| 456 | **user-service** | `POST` | `/api/v1/auth/social-login/{provider}` | `UnifiedAuthenticationController.socialLoginWithProvider` | YES | BACKEND-ONLY |
| 457 | **user-service** | `POST` | `/api/v1/auth/oauth/continue` | `UnifiedAuthenticationController.oauthContinue` | YES | CONNECTED |
| 458 | **user-service** | `GET` | `/api/v1/auth/oauth/providers` | `UnifiedAuthenticationController.getOAuthProviders` | YES | CONNECTED |
| 459 | **user-service** | `GET` | `/api/v1/users/stats` | `UserController.getUserStats` | YES | CONNECTED |
| 460 | **user-service** | `GET` | `/api/v1/users/me` | `UserController.getProfile` | YES | BACKEND-ONLY |
| 461 | **user-service** | `PUT` | `/api/v1/users/me` | `UserController.updateProfile` | YES | BACKEND-ONLY |
| 462 | **user-service** | `GET` | `/api/v1/users/me/photo` | `UserController.uploadProfilePhoto` | YES | CONNECTED |
| 463 | **user-service** | `DELETE` | `/api/v1/users/me/photo` | `UserController.removeProfilePhoto` | YES | BACKEND-ONLY |
| 464 | **user-service** | `GET` | `/api/v1/users/me/cover-photo` | `UserController.uploadCoverPhoto` | YES | CONNECTED |
| 465 | **user-service** | `DELETE` | `/api/v1/users/me/cover-photo` | `UserController.removeCoverPhoto` | YES | BACKEND-ONLY |
| 466 | **user-service** | `POST` | `/api/v1/users/public/upload-photo` | `UserController.uploadPhotoPublic` | YES | BACKEND-ONLY |
| 467 | **user-service** | `DELETE` | `/api/v1/users/me` | `UserController.deleteAccount` | YES | BACKEND-ONLY |
| 468 | **user-service** | `GET` | `/api/v1/users` | `UserController.getAllUsers` | YES | BACKEND-ONLY |
| 469 | **user-service** | `GET` | `/api/v1/users/{id}` | `UserController.getUserById` | YES | CONNECTED |
| 470 | **user-service** | `PUT` | `/api/v1/users/{id}/status` | `UserController.updateUserStatus` | YES | CONNECTED |
| 471 | **user-service** | `DELETE` | `/api/v1/users/{id}` | `UserController.deleteUser` | YES | BACKEND-ONLY |
| 472 | **wishlist-service** | `POST` | `/api/v1/wishlist` | `WishlistController.add` | YES | CONNECTED |
| 473 | **wishlist-service** | `GET` | `/api/v1/wishlist` | `WishlistController.get` | YES | BACKEND-ONLY |
| 474 | **wishlist-service** | `GET` | `/api/v1/wishlist/{wishlistId}` | `WishlistController.getById` | YES | CONNECTED |
| 475 | **wishlist-service** | `GET` | `/api/v1/wishlist/check/{courseId}` | `WishlistController.contains` | YES | CONNECTED |
| 476 | **wishlist-service** | `POST` | `/api/v1/wishlist/{courseId}/move-to-cart` | `WishlistController.moveToCart` | YES | CONNECTED |
| 477 | **wishlist-service** | `DELETE` | `/api/v1/wishlist/{courseId}` | `WishlistController.remove` | YES | BACKEND-ONLY |
| 478 | **wishlist-service** | `DELETE` | `/api/v1/wishlist` | `WishlistController.clear` | YES | BACKEND-ONLY |


---

## 4. Sample Frontend UI Invocations & Backend Connectivity

| # | Method | UI Invocation Path | UI Source Files | Match Status |
|---|---|---|---|---|
| 1 | `GET` | `/api/v1/auth/login` | `api\adminApi.js, api\authApi.js` | VERIFIED & CONNECTED |
| 2 | `GET` | `/api/v1/admin/me` | `api\adminApi.js, api\authApi.js` | VERIFIED & CONNECTED |
| 3 | `GET` | `/api/v1/admin/me/photo` | `api\adminApi.js` | EDGE CASE / ALIAS |
| 4 | `GET` | `/api/v1/admin/me/cover-photo` | `api\adminApi.js` | EDGE CASE / ALIAS |
| 5 | `GET` | `/api/v1/admin/register` | `api\adminApi.js, api\authApi.js` | VERIFIED & CONNECTED |
| 6 | `GET` | `/api/v1/admin/reports/users` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 7 | `GET` | `/api/v1/admin/reports/orders` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 8 | `GET` | `/api/v1/admin/reports/revenue` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 9 | `GET` | `/api/v1/admin/reports/courses` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 10 | `GET` | `/api/v1/admin/users` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 11 | `GET` | `/api/v1/admin/users/${userId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 12 | `GET` | `/api/v1/admin/users/${userId}/status` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 13 | `GET` | `/api/v1/admin/instructors` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 14 | `GET` | `/api/v1/admin/instructors/applications` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 15 | `GET` | `/api/v1/admin/instructors/applications/${applicationId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 16 | `GET` | `/api/v1/admin/instructors/applications/status/${status}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 17 | `GET` | `/api/v1/admin/instructors/applications/${applicationId}/approve` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 18 | `GET` | `/api/v1/admin/instructors/applications/${applicationId}/reject` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 19 | `GET` | `/api/v1/admin/instructors/applications/${applicationId}/request-info` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 20 | `GET` | `/api/v1/admin/instructors/${instructorId}/courses` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 21 | `GET` | `/api/v1/admin/courses` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 22 | `GET` | `/api/v1/admin/courses/${courseId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 23 | `GET` | `/api/v1/admin/content/${courseId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 24 | `GET` | `/api/v1/admin/courses/${courseId}/approve` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 25 | `GET` | `/api/v1/admin/courses/${courseId}/reject` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 26 | `GET` | `/api/v1/courses/${courseId}/students` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 27 | `GET` | `/api/v1/admin/courses/${courseId}/sections` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 28 | `GET` | `/api/v1/admin/sections/${sectionId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 29 | `GET` | `/api/v1/admin/sections/${sectionId}/lectures` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 30 | `GET` | `/api/v1/admin/sections/${sectionId}/lectures/${lectureId}/approve` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 31 | `GET` | `/api/v1/admin/sections/${sectionId}/lectures/${lectureId}/reject` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 32 | `GET` | `/api/v1/admin/sections/${sectionId}/lectures/${lectureId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 33 | `GET` | `/api/v1/admin/orders` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 34 | `GET` | `/api/v1/admin/orders/${orderId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 35 | `GET` | `/api/v1/admin/orders/${orderId}/status` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 36 | `GET` | `/api/v1/admin/orders/${orderId}/refund` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 37 | `GET` | `/api/v1/admin/payments` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 38 | `GET` | `/api/v1/admin/payments/${paymentId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 39 | `GET` | `/api/v1/coupons` | `api\adminApi.js, api\couponApi.js` | VERIFIED & CONNECTED |
| 40 | `GET` | `/api/v1/coupons/${couponId}` | `api\adminApi.js, api\couponApi.js` | VERIFIED & CONNECTED |
| 41 | `GET` | `/api/v1/coupons/${couponId}/activate` | `api\adminApi.js, api\couponApi.js` | VERIFIED & CONNECTED |
| 42 | `GET` | `/api/v1/coupons/${couponId}/deactivate` | `api\adminApi.js, api\couponApi.js` | VERIFIED & CONNECTED |
| 43 | `GET` | `/api/v1/coupons/validate/${code}` | `api\adminApi.js, api\couponApi.js` | VERIFIED & CONNECTED |
| 44 | `GET` | `/api/v1/admin/reviews` | `api\adminApi.js, api\reviewApi.js` | VERIFIED & CONNECTED |
| 45 | `GET` | `/api/v1/admin/reviews/${reviewId}` | `api\adminApi.js, api\reviewApi.js` | VERIFIED & CONNECTED |
| 46 | `GET` | `/api/v1/admin/settings/platform` | `api\adminApi.js, pages\admin\Settings.jsx` | VERIFIED & CONNECTED |
| 47 | `GET` | `/api/v1/admin/settings/payment` | `api\adminApi.js, pages\admin\Settings.jsx` | VERIFIED & CONNECTED |
| 48 | `GET` | `/api/v1/admin/settings/notifications` | `api\adminApi.js, pages\admin\Settings.jsx` | VERIFIED & CONNECTED |
| 49 | `GET` | `/api/v1/admin/broadcast` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 50 | `GET` | `/api/v1/admin/reprocess-dlq` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 51 | `GET` | `/api/v1/admin/system-health` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 52 | `GET` | `/api/v1/admin/banners` | `api\adminApi.js, api\courseApi.js` | VERIFIED & CONNECTED |
| 53 | `GET` | `/api/v1/admin/banners/${bannerId}` | `api\adminApi.js, api\courseApi.js` | VERIFIED & CONNECTED |
| 54 | `GET` | `/api/v1/admin/banners/${bannerId}/status` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 55 | `GET` | `/api/v1/admin/banners/reorder` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 56 | `GET` | `/api/v1/admin/banners/${bannerId}/analytics` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 57 | `GET` | `/api/v1/admin/banners/analytics` | `api\adminApi.js` | EDGE CASE / ALIAS |
| 58 | `GET` | `/api/v1/admin/banners/upload-image` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 59 | `GET` | `/api/v1/admin/banners/validate-image` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 60 | `GET` | `/api/v1/admin/banners/deleted` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 61 | `GET` | `/api/v1/admin/banners/${bannerId}/restore` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 62 | `GET` | `/api/v1/admin/banners/target/${targetType}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 63 | `GET` | `/api/v1/admin/banners/${bannerId}/conversion` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 64 | `GET` | `/api/v1/admin/login` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 65 | `GET` | `/api/v1/admin/login/otp/request` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 66 | `GET` | `/api/v1/admin/login/otp/verify` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 67 | `GET` | `/api/v1/admin/login/otp/resend` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 68 | `GET` | `/api/v1/admin/password/forgot` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 69 | `GET` | `/api/v1/admin/password/verify-otp` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 70 | `GET` | `/api/v1/admin/password/otp/resend` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 71 | `GET` | `/api/v1/admin/password/reset` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 72 | `GET` | `/api/v1/admin/email/change-request` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 73 | `GET` | `/api/v1/admin/email/verify-old` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 74 | `GET` | `/api/v1/admin/email/verify-new` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 75 | `GET` | `/api/v1/admin/email/resend-otp` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 76 | `GET` | `/api/v1/admin/email/change-request/${sessionId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 77 | `GET` | `/api/v1/admin/change-password` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 78 | `GET` | `/api/v1/admin/change-password/verify-otp` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 79 | `GET` | `/api/v1/admin/change-password/resend-otp` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 80 | `GET` | `/api/v1/admin/instructors/${instructorId}` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 81 | `GET` | `/api/v1/admin/profile` | `api\adminApi.js` | VERIFIED & CONNECTED |
| 82 | `GET` | `/api/v1/admin/internal/users/${userId}/refresh-eligibility` | `api\adminApi.js` | EDGE CASE / ALIAS |
| 83 | `GET` | `/api/v1/assignments` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 84 | `GET` | `/api/v1/assignments/course/${courseId}/published` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 85 | `GET` | `/api/v1/assignments/course/${courseId}` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 86 | `GET` | `/api/v1/assignments/${assignmentId}/submission` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 87 | `GET` | `/api/v1/assignments/${assignmentId}/submission/submit` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 88 | `GET` | `/api/v1/assignments/submissions/${submissionId}/grade` | `api\assignmentApi.js` | VERIFIED & CONNECTED |
| 89 | `GET` | `/api/v1/auth/logout` | `api\authApi.js, services\authService.js` | VERIFIED & CONNECTED |
| 90 | `GET` | `/api/v1/auth/refresh` | `api\authApi.js` | VERIFIED & CONNECTED |
| 91 | `GET` | `/api/v1/auth/password/forgot` | `api\authApi.js` | VERIFIED & CONNECTED |
| 92 | `GET` | `/api/v1/auth/password/verify-otp` | `api\authApi.js` | VERIFIED & CONNECTED |
| 93 | `GET` | `/api/v1/auth/password/reset` | `api\authApi.js` | VERIFIED & CONNECTED |
| 94 | `GET` | `/api/v1/auth/verify-email` | `api\authApi.js, pages\admin\VerifyEmail.jsx` | VERIFIED & CONNECTED |
| 95 | `GET` | `/api/v1/auth/login/otp/request` | `api\authApi.js, services\authService.js` | VERIFIED & CONNECTED |
| 96 | `GET` | `/api/v1/auth/login/otp/verify` | `api\authApi.js, services\authService.js` | VERIFIED & CONNECTED |
| 97 | `GET` | `/api/v1/auth/register/resend-otp` | `api\authApi.js` | VERIFIED & CONNECTED |
| 98 | `GET` | `/api/v1/auth/change-password` | `api\authApi.js` | VERIFIED & CONNECTED |
| 99 | `GET` | `/api/v1/auth/switch-role` | `api\authApi.js` | VERIFIED & CONNECTED |
| 100 | `GET` | `/api/v1/auth/register` | `api\authApi.js, services\authService.js` | VERIFIED & CONNECTED |

