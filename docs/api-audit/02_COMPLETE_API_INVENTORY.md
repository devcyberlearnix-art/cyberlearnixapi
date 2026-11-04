# 02 — Complete Asivo LMS API Inventory

**Total Discovered Endpoints:** 478  
**Audit Scope:** 11 Microservices + API Gateway Controller Layer  
**Gateway Base URL:** `http://localhost:8080` (Container) / `http://localhost:8079` (Host Port)  

---

## 1. Summary of Endpoints per Microservice

| Microservice Name | Number of Audited Endpoints | Primary Gateway Route Prefix |
|---|---|---|
| **admin-service** | 126 | `/api/v1/admin/**` |
| **course-service** | 144 | `/api/v1/courses/**`, `/api/v1/banners/**` |
| **user-service** | 69 | `/api/v1/auth/**`, `/api/v1/users/**` |
| **notification-service** | 41 | `/api/v1/notifications/**` |
| **payment-service** | 25 | `/api/v1/payments/**`, `/test/**` |
| **instructor-service** | 19 | `/api/v1/instructors/**` |
| **coupon-service** | 15 | `/api/v1/coupons/**` |
| **review-service** | 12 | `/api/v1/reviews/**` |
| **cart-service** | 11 | `/api/v1/cart/**` |
| **order-service** | 9 | `/api/v1/orders/**` |
| **wishlist-service** | 7 | `/api/v1/wishlist/**` |
| **Total Endpoints** | **478** | **All Managed via API Gateway** |

---

## 2. Complete Forensic Endpoint Matrix

| # | Microservice | HTTP Method | Gateway Route / Path | Controller & Method | Authentication / Authorization | Parameters | Request Body |
|---|---|---|---|---|---|---|---|
| 1 | **admin-service** | `POST` | `/api/v1/admin/banners` | `AdminBannerController.createBanner` | Public | - | `Object>` |
| 2 | **admin-service** | `GET` | `/api/v1/admin/banners` | `AdminBannerController.getAllBanners` | Public | - | - |
| 3 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.getBannerById` | Public | bannerId (path) | - |
| 4 | **admin-service** | `PUT` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.updateBanner` | Public | bannerId (path) | `Object>` |
| 5 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.partialUpdateBanner` | Public | bannerId (path) | `Object>` |
| 6 | **admin-service** | `PATCH` | `/api/v1/admin/banners/{bannerId}/status` | `AdminBannerController.updateBannerStatus` | Public | bannerId (path) | `Object>` |
| 7 | **admin-service** | `PATCH` | `/api/v1/admin/banners/reorder` | `AdminBannerController.reorderBanners` | Public | - | `Object>` |
| 8 | **admin-service** | `DELETE` | `/api/v1/admin/banners/{bannerId}` | `AdminBannerController.deleteBanner` | Public | bannerId (path) | - |
| 9 | **admin-service** | `GET` | `/api/v1/admin/banners/{bannerId}/analytics` | `AdminBannerController.getBannerAnalytics` | Public | bannerId (path) | - |
| 10 | **admin-service** | `POST` | `/api/v1/admin/banners/upload-image` | `AdminBannerController.uploadBannerImage` | Public | file (query), imageType (query) | MultipartForm |
| 11 | **admin-service** | `POST` | `/api/v1/admin/banners/validate-image` | `AdminBannerController.validateBannerImage` | Public | file (query) | MultipartForm |
| 12 | **admin-service** | `GET` | `/api/v1/admin/banners/deleted` | `AdminBannerController.getDeletedBanners` | Public | - | - |
| 13 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/restore` | `AdminBannerController.restoreBanner` | Public | bannerId (path) | - |
| 14 | **admin-service** | `GET` | `/api/v1/admin/banners/target/{targetType}` | `AdminBannerController.getActiveBannersByTargetType` | Public | targetType (path) | - |
| 15 | **admin-service** | `POST` | `/api/v1/admin/banners/{bannerId}/conversion` | `AdminBannerController.trackBannerConversion` | Public | bannerId (path) | - |
| 16 | **admin-service** | `POST` | `/api/v1/admin/register` | `AdminController.register` | Bearer JWT | - | `AdminRegisterRequest` |
| 17 | **admin-service** | `POST` | `/api/v1/admin/login` | `AdminController.login` | Bearer JWT | - | `AdminLoginRequest` |
| 18 | **admin-service** | `POST` | `/api/v1/admin/login/otp/request` | `AdminController.requestLoginOtp` | Bearer JWT | - | `LoginOtpRequest` |
| 19 | **admin-service** | `POST` | `/api/v1/admin/login/otp/verify` | `AdminController.verifyLoginOtp` | Bearer JWT | - | `LoginOtpVerifyRequest` |
| 20 | **admin-service** | `POST` | `/api/v1/admin/login/otp/resend` | `AdminController.resendLoginOtp` | Bearer JWT | - | `ResendOtpRequest` |
| 21 | **admin-service** | `POST` | `/api/v1/admin/password/forgot` | `AdminController.forgotPassword` | Bearer JWT | - | `ForgotPasswordRequest` |
| 22 | **admin-service** | `POST` | `/api/v1/admin/password/verify-otp` | `AdminController.verifyPasswordOtp` | Bearer JWT | - | `VerifyOtpRequest` |
| 23 | **admin-service** | `POST` | `/api/v1/admin/password/otp/resend` | `AdminController.resendPasswordOtp` | Bearer JWT | - | `ResendOtpRequest` |
| 24 | **admin-service** | `POST` | `/api/v1/admin/password/reset` | `AdminController.resetPassword` | Bearer JWT | - | `PasswordResetRequest` |
| 25 | **admin-service** | `GET` | `/api/v1/admin/profile` | `AdminController.updateProfile` | Bearer JWT | - | `UpdateAdminProfileRequest` |
| 26 | **admin-service** | `GET` | `/api/v1/admin/profile` | `AdminController.getProfile` | Bearer JWT | - | - |
| 27 | **admin-service** | `GET` | `/api/v1/admin/profile/photo` | `AdminController.uploadProfilePhoto` | Bearer JWT | photo (query), file (query) | MultipartForm |
| 28 | **admin-service** | `DELETE` | `/api/v1/admin/profile/photo` | `AdminController.deleteProfilePhoto` | Bearer JWT | - | - |
| 29 | **admin-service** | `GET` | `/api/v1/admin/profile/cover-photo` | `AdminController.uploadCoverPhoto` | Bearer JWT | coverPhoto (query), file (query) | MultipartForm |
| 30 | **admin-service** | `DELETE` | `/api/v1/admin/profile/cover-photo` | `AdminController.deleteCoverPhoto` | Bearer JWT | - | - |
| 31 | **admin-service** | `GET` | `/api/v1/admin/courses` | `AdminCourseController.getAllCourses` | Bearer JWT | - | - |
| 32 | **admin-service** | `GET` | `/api/v1/admin/courses/{courseId}` | `AdminCourseController.getCourseById` | Bearer JWT | courseId (path) | - |
| 33 | **admin-service** | `GET` | `/api/v1/admin/content/{courseId}` | `AdminCourseController.getCourseContent` | Bearer JWT | courseId (path) | - |
| 34 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/approve` | `AdminCourseController.approveCourse` | Bearer JWT | courseId (path) | - |
| 35 | **admin-service** | `PUT` | `/api/v1/admin/courses/{courseId}/reject` | `AdminCourseController.rejectCourse` | Bearer JWT | courseId (path) | - |
| 36 | **admin-service** | `DELETE` | `/api/v1/admin/courses/{courseId}` | `AdminCourseController.deleteCourse` | Bearer JWT | courseId (path) | - |
| 37 | **admin-service** | `POST` | `/api/v1/admin/courses/{courseId}/sections` | `AdminCourseController.createSection` | Bearer JWT | courseId (path) | `Object>` |
| 38 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}` | `AdminCourseController.deleteSection` | Bearer JWT | sectionId (path) | - |
| 39 | **admin-service** | `POST` | `/api/v1/admin/sections/{sectionId}/lectures` | `AdminCourseController.createLecture` | Bearer JWT | sectionId (path) | `Object>` |
| 40 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/approve` | `AdminCourseController.approveLecture` | Bearer JWT | sectionId (path), lectureId (path) | - |
| 41 | **admin-service** | `PUT` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}/reject` | `AdminCourseController.rejectLecture` | Bearer JWT | sectionId (path), lectureId (path) | - |
| 42 | **admin-service** | `DELETE` | `/api/v1/admin/sections/{sectionId}/lectures/{lectureId}` | `AdminCourseController.deleteLecture` | Bearer JWT | sectionId (path), lectureId (path) | - |
| 43 | **admin-service** | `GET` | `/api/v1/admin/instructors/{instructorId}/courses` | `AdminCourseController.getCoursesByInstructor` | Bearer JWT | instructorId (path) | - |
| 44 | **admin-service** | `POST` | `/api/v1/admin/email/change-request` | `AdminEmailChangeController.initiateEmailChange` | Bearer JWT | - | `AdminEmailChangeRequestDto` |
| 45 | **admin-service** | `POST` | `/api/v1/admin/email/verify-old` | `AdminEmailChangeController.verifyOldEmail` | Bearer JWT | - | `AdminVerifyOldEmailDto` |
| 46 | **admin-service** | `POST` | `/api/v1/admin/email/verify-new` | `AdminEmailChangeController.verifyNewEmail` | Bearer JWT | - | `AdminVerifyNewEmailDto` |
| 47 | **admin-service** | `POST` | `/api/v1/admin/email/resend-otp` | `AdminEmailChangeController.resendEmailChangeOtp` | Bearer JWT | - | `AdminResendEmailChangeOtpDto` |
| 48 | **admin-service** | `GET` | `/api/v1/admin/email/change-request/{sessionId}` | `AdminEmailChangeController.getEmailChangeSession` | Bearer JWT | sessionId (path) | - |
| 49 | **admin-service** | `GET` | `/api/v1/admin/orders` | `AdminOrderController.getAllOrders` | Bearer JWT | Authorization (header) | - |
| 50 | **admin-service** | `GET` | `/api/v1/admin/orders/{id}` | `AdminOrderController.getOrderById` | Bearer JWT | id (path), Authorization (header) | - |
| 51 | **admin-service** | `PUT` | `/api/v1/admin/orders/{id}/status` | `AdminOrderController.updateOrderStatus` | Bearer JWT | id (path), status (query), Authorization (header) | - |
| 52 | **admin-service** | `POST` | `/api/v1/admin/orders/{id}/refund` | `AdminOrderController.processRefund` | Bearer JWT | id (path), Authorization (header) | - |
| 53 | **admin-service** | `POST` | `/api/v1/admin/change-password` | `AdminPasswordChangeController.initiatePasswordChange` | Bearer JWT | - | `AdminPasswordChangeDto` |
| 54 | **admin-service** | `POST` | `/api/v1/admin/change-password/verify-otp` | `AdminPasswordChangeController.verifyPasswordOtp` | Bearer JWT | - | `VerifyAdminPasswordOtpDto` |
| 55 | **admin-service** | `POST` | `/api/v1/admin/change-password/resend-otp` | `AdminPasswordChangeController.resendPasswordOtp` | Bearer JWT | - | `AdminResendPasswordOtpDto` |
| 56 | **admin-service** | `GET` | `/api/v1/admin/payments` | `AdminPaymentController.getAllPayments` | Bearer JWT | - | - |
| 57 | **admin-service** | `GET` | `/api/v1/admin/payments/{id}` | `AdminPaymentController.getPaymentById` | Bearer JWT | id (path) | - |
| 58 | **admin-service** | `GET` | `/api/v1/admin/reports/users` | `AdminReportController.getUsersReport` | Bearer JWT | Authorization (header) | - |
| 59 | **admin-service** | `GET` | `/api/v1/admin/reports/courses` | `AdminReportController.getCoursesReport` | Bearer JWT | Authorization (header) | - |
| 60 | **admin-service** | `GET` | `/api/v1/admin/reports/revenue` | `AdminReportController.getRevenueReport` | Bearer JWT | - | - |
| 61 | **admin-service** | `GET` | `/api/v1/admin/reports/orders` | `AdminReportController.getOrdersReport` | Bearer JWT | - | - |
| 62 | **admin-service** | `PUT` | `/api/v1/admin/settings/platform` | `AdminReportController.updatePlatform` | Bearer JWT | - | `Object>` |
| 63 | **admin-service** | `PUT` | `/api/v1/admin/settings/payment` | `AdminReportController.updatePayment` | Bearer JWT | - | `Object>` |
| 64 | **admin-service** | `PUT` | `/api/v1/admin/settings/notifications` | `AdminReportController.updateNotifications` | Bearer JWT | - | `Object>` |
| 65 | **admin-service** | `GET` | `/api/v1/admin/reviews` | `AdminReviewController.getAllReviews` | Bearer JWT | - | - |
| 66 | **admin-service** | `DELETE` | `/api/v1/admin/reviews/{id}` | `AdminReviewController.deleteReview` | Bearer JWT | id (path) | - |
| 67 | **admin-service** | `GET` | `/api/v1/admin/users` | `AdminUserController.getAllUsers` | Bearer JWT | page (query), size (query) | - |
| 68 | **admin-service** | `GET` | `/api/v1/admin/users/{id}` | `AdminUserController.getUserById` | Bearer JWT | id (path) | - |
| 69 | **admin-service** | `PUT` | `/api/v1/admin/users/{id}/status` | `AdminUserController.updateUserStatus` | Bearer JWT | id (path) | `UpdateUserStatusRequest` |
| 70 | **admin-service** | `DELETE` | `/api/v1/admin/users/{id}` | `AdminUserController.deleteUser` | Bearer JWT | id (path) | - |
| 71 | **admin-service** | `GET` | `/api/v1/admin/instructors` | `AdminUserController.getAllInstructors` | Bearer JWT | Authorization (header) | - |
| 72 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications` | `AdminUserController.getAllInstructorApplicationsDetailed` | Bearer JWT | Authorization (header), status (query), page (query), size (query) | - |
| 73 | **admin-service** | `GET` | `/api/v1/admin/instructors/applications/status/{status}` | `AdminUserController.getInstructorApplicationsByStatusLegacy` | Bearer JWT | status (path), Authorization (header), page (query), size (query) | - |
| 74 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/approve` | `AdminUserController.approveInstructorApplicationByApplicationId` | Bearer JWT | applicationId (path), Authorization (header) | - |
| 75 | **admin-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `AdminUserController.rejectInstructorApplicationByApplicationId` | Bearer JWT | applicationId (path), Authorization (header) | - |
| 76 | **admin-service** | `DELETE` | `/api/v1/admin/instructors/{id}` | `AdminUserController.deleteInstructor` | Bearer JWT | id (path) | - |
| 77 | **admin-service** | `GET` | `/api/v1/admin/testimonials` | `CmsAuxiliaryAdminController.getTestimonials` | Bearer JWT | - | - |
| 78 | **admin-service** | `POST` | `/api/v1/admin/testimonials` | `CmsAuxiliaryAdminController.createTestimonial` | Bearer JWT | - | `CmsTestimonial` |
| 79 | **admin-service** | `PUT` | `/api/v1/admin/testimonials/{id}` | `CmsAuxiliaryAdminController.updateTestimonial` | Bearer JWT | id (path) | `CmsTestimonial` |
| 80 | **admin-service** | `DELETE` | `/api/v1/admin/testimonials/{id}` | `CmsAuxiliaryAdminController.deleteTestimonial` | Bearer JWT | id (path) | - |
| 81 | **admin-service** | `GET` | `/api/v1/admin/website-stats` | `CmsAuxiliaryAdminController.getStatistics` | Bearer JWT | - | - |
| 82 | **admin-service** | `PUT` | `/api/v1/admin/website-stats` | `CmsAuxiliaryAdminController.updateStatistics` | Bearer JWT | - | `List<CmsWebsiteStatistic>` |
| 83 | **admin-service** | `GET` | `/api/v1/admin/footer` | `CmsAuxiliaryAdminController.getFooter` | Bearer JWT | - | - |
| 84 | **admin-service** | `PUT` | `/api/v1/admin/footer` | `CmsAuxiliaryAdminController.updateFooter` | Bearer JWT | - | `Object>` |
| 85 | **admin-service** | `GET` | `/api/v1/admin/site-settings` | `CmsAuxiliaryAdminController.getSiteSettings` | Bearer JWT | - | - |
| 86 | **admin-service** | `PUT` | `/api/v1/admin/site-settings` | `CmsAuxiliaryAdminController.updateSiteSettings` | Bearer JWT | - | `String>` |
| 87 | **admin-service** | `PATCH` | `/api/v1/admin/site-settings/{key}` | `CmsAuxiliaryAdminController.updateSetting` | Bearer JWT | key (path) | `String>` |
| 88 | **admin-service** | `GET` | `/api/v1/admin/seo` | `CmsAuxiliaryAdminController.getSeoMetadata` | Bearer JWT | - | - |
| 89 | **admin-service** | `PUT` | `/api/v1/admin/seo/{pageKey}` | `CmsAuxiliaryAdminController.updateSeoMetadata` | Bearer JWT | pageKey (path) | `CmsSeoMetadata` |
| 90 | **admin-service** | `POST` | `/api/v1/admin/media/upload` | `CmsAuxiliaryAdminController.uploadMedia` | Bearer JWT | file (query), altText (query) | MultipartForm |
| 91 | **admin-service** | `GET` | `/api/v1/admin/media` | `CmsAuxiliaryAdminController.getMediaLibrary` | Bearer JWT | page (query), size (query) | - |
| 92 | **admin-service** | `DELETE` | `/api/v1/admin/media/{id}` | `CmsAuxiliaryAdminController.deleteMedia` | Bearer JWT | id (path) | - |
| 93 | **admin-service** | `GET` | `/api/v1/admin/landing-page/hero` | `CmsHeroAdminController.getHero` | Bearer JWT | - | - |
| 94 | **admin-service** | `PUT` | `/api/v1/admin/landing-page/hero` | `CmsHeroAdminController.updateHero` | Bearer JWT | - | `HeroDto` |
| 95 | **admin-service** | `POST` | `/api/v1/admin/landing-page/hero/image` | `CmsHeroAdminController.uploadHeroImage` | Bearer JWT | file (query), imageType (query) | MultipartForm |
| 96 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/hero/status` | `CmsHeroAdminController.setHeroVisibility` | Bearer JWT | - | `VisibilityRequest` |
| 97 | **admin-service** | `GET` | `/api/v1/admin/landing-page` | `CmsLandingPageAdminController.getDraft` | Bearer JWT | - | - |
| 98 | **admin-service** | `PUT` | `/api/v1/admin/landing-page` | `CmsLandingPageAdminController.updateDraft` | Bearer JWT | - | `Object>` |
| 99 | **admin-service** | `POST` | `/api/v1/admin/landing-page/publish` | `CmsLandingPageAdminController.publishPage` | Bearer JWT | - | `PublishRequest` |
| 100 | **admin-service** | `POST` | `/api/v1/admin/landing-page/unpublish` | `CmsLandingPageAdminController.unpublishPage` | Bearer JWT | - | - |
| 101 | **admin-service** | `GET` | `/api/v1/admin/landing-page/preview` | `CmsLandingPageAdminController.getPreview` | Bearer JWT | - | - |
| 102 | **admin-service** | `GET` | `/api/v1/admin/landing-page/revisions` | `CmsLandingPageAdminController.getRevisions` | Bearer JWT | - | - |
| 103 | **admin-service** | `GET` | `/api/v1/admin/landing-page/revisions/{id}` | `CmsLandingPageAdminController.getRevision` | Bearer JWT | id (path) | - |
| 104 | **admin-service** | `POST` | `/api/v1/admin/landing-page/revisions/{id}/restore` | `CmsLandingPageAdminController.restoreRevision` | Bearer JWT | id (path) | - |
| 105 | **admin-service** | `GET` | `/api/v1/admin/navigation` | `CmsNavigationAdminController.getNavigation` | Bearer JWT | - | - |
| 106 | **admin-service** | `POST` | `/api/v1/admin/navigation` | `CmsNavigationAdminController.createNavItem` | Bearer JWT | - | `CmsNavigationItem` |
| 107 | **admin-service** | `PUT` | `/api/v1/admin/navigation/{id}` | `CmsNavigationAdminController.updateNavItem` | Bearer JWT | id (path) | `CmsNavigationItem` |
| 108 | **admin-service** | `DELETE` | `/api/v1/admin/navigation/{id}` | `CmsNavigationAdminController.deleteNavItem` | Bearer JWT | id (path) | - |
| 109 | **admin-service** | `PATCH` | `/api/v1/admin/navigation/reorder` | `CmsNavigationAdminController.reorderNavItems` | Bearer JWT | - | `ReorderRequest` |
| 110 | **admin-service** | `GET` | `/api/v1/public/landing-page` | `CmsPublicController.getLandingPage` | Public | - | - |
| 111 | **admin-service** | `GET` | `/api/v1/public/landing-page/hero` | `CmsPublicController.getHero` | Public | - | - |
| 112 | **admin-service** | `GET` | `/api/v1/public/navigation` | `CmsPublicController.getNavigation` | Public | - | - |
| 113 | **admin-service** | `GET` | `/api/v1/public/landing-page/sections` | `CmsPublicController.getSections` | Public | - | - |
| 114 | **admin-service** | `GET` | `/api/v1/public/site-settings` | `CmsPublicController.getSiteSettings` | Public | - | - |
| 115 | **admin-service** | `GET` | `/api/v1/public/banners` | `CmsPublicController.getPublicBanners` | Public | position (query) | - |
| 116 | **admin-service** | `GET` | `/api/v1/public/seo/{pageKey}` | `CmsPublicController.getSeoMetadata` | Public | pageKey (path) | - |
| 117 | **admin-service** | `GET` | `/api/v1/public/testimonials` | `CmsPublicController.getTestimonials` | Public | - | - |
| 118 | **admin-service** | `GET` | `/api/v1/public/website-stats` | `CmsPublicController.getWebsiteStats` | Public | - | - |
| 119 | **admin-service** | `GET` | `/api/v1/public/footer` | `CmsPublicController.getFooter` | Public | - | - |
| 120 | **admin-service** | `GET` | `/api/v1/public/media/{fileName}` | `CmsPublicController.getMedia` | Public | fileName (path) | - |
| 121 | **admin-service** | `GET` | `/api/v1/admin/landing-page/sections` | `CmsSectionAdminController.getSections` | Bearer JWT | - | - |
| 122 | **admin-service** | `POST` | `/api/v1/admin/landing-page/sections` | `CmsSectionAdminController.createSection` | Bearer JWT | - | `CmsSection` |
| 123 | **admin-service** | `PUT` | `/api/v1/admin/landing-page/sections/{id}` | `CmsSectionAdminController.updateSection` | Bearer JWT | id (path) | `CmsSection` |
| 124 | **admin-service** | `DELETE` | `/api/v1/admin/landing-page/sections/{id}` | `CmsSectionAdminController.deleteSection` | Bearer JWT | id (path) | - |
| 125 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/sections/reorder` | `CmsSectionAdminController.reorderSections` | Bearer JWT | - | `ReorderRequest` |
| 126 | **admin-service** | `PATCH` | `/api/v1/admin/landing-page/sections/{id}/visibility` | `CmsSectionAdminController.toggleSectionVisibility` | Bearer JWT | id (path) | `VisibilityRequest` |
| 127 | **cart-service** | `POST` | `/api/v1/cart` | `CartController.addToCart` | Bearer JWT | - | `CartRequest` |
| 128 | **cart-service** | `GET` | `/api/v1/cart` | `CartController.getCart` | Bearer JWT | - | - |
| 129 | **cart-service** | `GET` | `/api/v1/cart/summary` | `CartController.getCartSummary` | Bearer JWT | - | - |
| 130 | **cart-service** | `PUT` | `/api/v1/cart/coupon` | `CartController.applyCoupon` | Bearer JWT | - | `CouponRequest` |
| 131 | **cart-service** | `DELETE` | `/api/v1/cart/coupon` | `CartController.removeCoupon` | Bearer JWT | - | - |
| 132 | **cart-service** | `DELETE` | `/api/v1/cart/{courseId}` | `CartController.removeCourse` | Bearer JWT | courseId (path) | - |
| 133 | **cart-service** | `DELETE` | `/api/v1/cart` | `CartController.clearCart` | Bearer JWT | - | - |
| 134 | **cart-service** | `POST` | `/api/v1/cart/checkout` | `CartController.checkout` | Bearer JWT | Authorization (header) | - |
| 135 | **cart-service** | `GET` | `/api/v1/cart/internal/{userId}` | `CartController.getCartInternal` | Bearer JWT | userId (path) | - |
| 136 | **cart-service** | `DELETE` | `/api/v1/cart/internal/{userId}` | `CartController.clearCartInternal` | Bearer JWT | userId (path) | - |
| 137 | **cart-service** | `POST` | `/api/v1/cart/internal/add` | `CartController.addToCartInternal` | Bearer JWT | X-User-Id (header) | `com.lms.cart_service.dto.CartRequest` |
| 138 | **coupon-service** | `POST` | `/api/v1/coupons` | `CouponController.create` | Bearer JWT | - | `CouponCreateRequest` |
| 139 | **coupon-service** | `POST` | `/api/v1/coupons/bulk` | `CouponController.bulk` | Bearer JWT | - | `BulkRequest` |
| 140 | **coupon-service** | `GET` | `/api/v1/coupons` | `CouponController.getAll` | Bearer JWT | - | - |
| 141 | **coupon-service** | `GET` | `/api/v1/coupons/{couponId}` | `CouponController.getDetails` | Bearer JWT | couponId (path) | - |
| 142 | **coupon-service** | `GET` | `/api/v1/coupons/validate/{code}` | `CouponController.validateByCode` | Bearer JWT | code (path) | - |
| 143 | **coupon-service** | `PUT` | `/api/v1/coupons/{couponId}` | `CouponController.update` | Bearer JWT | couponId (path) | `CouponCreateRequest` |
| 144 | **coupon-service** | `DELETE` | `/api/v1/coupons/{couponId}` | `CouponController.delete` | Bearer JWT | couponId (path) | - |
| 145 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/activate` | `CouponController.activate` | Bearer JWT | couponId (path) | - |
| 146 | **coupon-service** | `PATCH` | `/api/v1/coupons/{couponId}/deactivate` | `CouponController.deactivate` | Bearer JWT | couponId (path) | - |
| 147 | **coupon-service** | `GET` | `/api/v1/coupons/my` | `CouponController.getMyCoupons` | Bearer JWT | - | - |
| 148 | **coupon-service** | `GET` | `/api/v1/coupons/campaigns` | `CouponController.getCampaigns` | Bearer JWT | - | - |
| 149 | **coupon-service** | `POST` | `/api/v1/coupons/validate` | `CouponController.validate` | Bearer JWT | - | `ValidateRequest` |
| 150 | **coupon-service** | `POST` | `/api/v1/coupons/best-discount` | `CouponController.bestDiscount` | Bearer JWT | - | `AutoApplyRequest` |
| 151 | **coupon-service** | `POST` | `/api/v1/coupons/redeem` | `CouponController.redeem` | Bearer JWT | - | `RedeemRequest` |
| 152 | **coupon-service** | `POST` | `/api/v1/coupons/assign-user` | `CouponController.assign` | Bearer JWT | - | `String>` |
| 153 | **course-service** | `POST` | `/api/v1/assignments` | `AssignmentController.createAssignment` | Bearer JWT | - | `AssignmentRequest` |
| 154 | **course-service** | `PUT` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.updateAssignment` | Bearer JWT | assignmentId (path) | `AssignmentRequest` |
| 155 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.getAssignment` | Bearer JWT | assignmentId (path) | - |
| 156 | **course-service** | `DELETE` | `/api/v1/assignments/{assignmentId}` | `AssignmentController.deleteAssignment` | Bearer JWT | assignmentId (path) | - |
| 157 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/publish` | `AssignmentController.publishAssignment` | Bearer JWT | assignmentId (path) | - |
| 158 | **course-service** | `PATCH` | `/api/v1/assignments/{assignmentId}/unpublish` | `AssignmentController.unpublishAssignment` | Bearer JWT | assignmentId (path) | - |
| 159 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}` | `AssignmentController.getAssignmentsByCourse` | Bearer JWT | courseId (path) | - |
| 160 | **course-service** | `GET` | `/api/v1/assignments/section/{sectionId}` | `AssignmentController.getAssignmentsBySection` | Bearer JWT | sectionId (path) | - |
| 161 | **course-service** | `GET` | `/api/v1/assignments/course/{courseId}/published` | `AssignmentController.getPublishedAssignmentsByCourse` | Bearer JWT | courseId (path) | - |
| 162 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission` | `AssignmentController.createOrUpdateSubmission` | Bearer JWT | assignmentId (path) | `SubmissionRequest` |
| 163 | **course-service** | `POST` | `/api/v1/assignments/{assignmentId}/submission/submit` | `AssignmentController.submitAssignment` | Bearer JWT | assignmentId (path) | - |
| 164 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submission` | `AssignmentController.getSubmission` | Bearer JWT | assignmentId (path) | - |
| 165 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/result` | `AssignmentController.getSubmissionResult` | Bearer JWT | assignmentId (path) | - |
| 166 | **course-service** | `GET` | `/api/v1/assignments/student/submissions` | `AssignmentController.getSubmissionsByStudent` | Bearer JWT | - | - |
| 167 | **course-service** | `GET` | `/api/v1/assignments/{assignmentId}/submissions` | `AssignmentController.getSubmissionsByAssignment` | Bearer JWT | assignmentId (path) | - |
| 168 | **course-service** | `GET` | `/api/v1/assignments/submissions/{submissionId}` | `AssignmentController.getSubmissionById` | Bearer JWT | submissionId (path) | - |
| 169 | **course-service** | `PATCH` | `/api/v1/assignments/submissions/{submissionId}/grade` | `AssignmentController.gradeSubmission` | Bearer JWT | submissionId (path) | `GradingRequest` |
| 170 | **course-service** | `POST` | `/api/v1/admin/banners` | `BannerController.createBanner` | Public | userId (header) | `BannerCreateRequest` |
| 171 | **course-service** | `POST` | `/api/v1/admin/banners/upload-image` | `BannerController.uploadBannerImage` | Public | file (query), imageType (query) | MultipartForm |
| 172 | **course-service** | `POST` | `/api/v1/admin/banners/validate-image` | `BannerController.validateBannerImage` | Public | file (query) | MultipartForm |
| 173 | **course-service** | `GET` | `/api/v1/admin/banners` | `BannerController.getAllBanners` | Public | - | - |
| 174 | **course-service** | `GET` | `/api/v1/admin/banners/deleted` | `BannerController.getDeletedBanners` | Public | - | - |
| 175 | **course-service** | `GET` | `/api/v1/admin/banners/{id}` | `BannerController.getBannerById` | Public | id (path) | - |
| 176 | **course-service** | `PUT` | `/api/v1/admin/banners/{id}` | `BannerController.updateBanner` | Public | id (path), userId (header) | `BannerUpdateRequest` |
| 177 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}` | `BannerController.partialUpdateBanner` | Public | id (path), userId (header) | `BannerPartialUpdateRequest` |
| 178 | **course-service** | `PATCH` | `/api/v1/admin/banners/{id}/status` | `BannerController.updateBannerStatus` | Public | id (path), userId (header) | `BannerStatusUpdateRequest` |
| 179 | **course-service** | `PATCH` | `/api/v1/admin/banners/reorder` | `BannerController.reorderBanners` | Public | userId (header) | `BannerReorderRequest` |
| 180 | **course-service** | `DELETE` | `/api/v1/admin/banners/{id}` | `BannerController.deleteBanner` | Public | id (path), userId (header) | - |
| 181 | **course-service** | `POST` | `/api/v1/admin/banners/{id}/restore` | `BannerController.restoreBanner` | Public | id (path), userId (header) | - |
| 182 | **course-service** | `GET` | `/api/v1/admin/banners/{id}/analytics` | `BannerController.getBannerAnalytics` | Public | id (path) | - |
| 183 | **course-service** | `GET` | `/api/v1/certificates/courses/{courseId}` | `CertificateController.getCourseCertificate` | Bearer JWT | courseId (path) | - |
| 184 | **course-service** | `GET` | `/api/v1/certificates/{certificateId}` | `CertificateController.getCertificateById` | Bearer JWT | certificateId (path) | - |
| 185 | **course-service** | `GET` | `/api/v1/certificates/my` | `CertificateController.getMyCertificates` | Bearer JWT | - | - |
| 186 | **course-service** | `GET` | `/api/v1/certificates/verify/{verificationCode}` | `CertificateController.verifyCertificate` | Bearer JWT | verificationCode (path) | - |
| 187 | **course-service** | `GET` | `/api/v1/certificates/admin/courses/{courseId}` | `CertificateController.getCertificatesByCourse` | Bearer JWT | courseId (path) | - |
| 188 | **course-service** | `PATCH` | `/api/v1/certificates/admin/{certificateId}/revoke` | `CertificateController.revokeCertificate` | Bearer JWT | certificateId (path) | `RevokeRequest` |
| 189 | **course-service** | `POST` | `/api/v1/upload/video` | `CloudinaryController.uploadVideo` | Bearer JWT | - | MultipartForm |
| 190 | **course-service** | `POST` | `/api/v1/upload/admin/banners/upload-image` | `CloudinaryController.uploadBannerImage` | Public | - | MultipartForm |
| 191 | **course-service** | `GET` | `/api/v1/courses/{courseId}/content` | `CourseContentController.getCourseContent` | Bearer JWT | courseId (path), authorization (header) | - |
| 192 | **course-service** | `GET` | `/api/v1/courses/lectures/{lectureId}/learn` | `CourseContentController.getLectureDetail` | Bearer JWT | lectureId (path), authorization (header) | - |
| 193 | **course-service** | `POST` | `/api/v1/courses` | `CourseController.createCourse` | Bearer JWT | - | `CourseRequestDTO` |
| 194 | **course-service** | `GET` | `/api/v1/courses/list` | `CourseController.getCourseList` | Bearer JWT | search (query), category (query), level (query), language (query), minPrice (query), maxPrice (query), premium (query), free (query), paid (query), sort (query), page (query), size (query) | - |
| 195 | **course-service** | `GET` | `/api/v1/courses/stats` | `CourseController.getCourseStats` | Bearer JWT | - | - |
| 196 | **course-service** | `GET` | `/api/v1/courses/featured` | `CourseController.getFeaturedCourses` | Bearer JWT | limit (query) | - |
| 197 | **course-service** | `GET` | `/api/v1/courses/trending` | `CourseController.getTrendingCourses` | Bearer JWT | page (query), size (query), category (query), level (query) | - |
| 198 | **course-service** | `POST` | `/api/v1/courses/{courseId}/impressions` | `CourseController.trackCourseImpression` | Bearer JWT | courseId (path), source (query) | - |
| 199 | **course-service** | `GET` | `/api/v1/courses/{id}` | `CourseController.getCourse` | Bearer JWT | id (path), authorization (header) | - |
| 200 | **course-service** | `PUT` | `/api/v1/courses/{id}` | `CourseController.updateCourse` | Bearer JWT | id (path) | `Course` |
| 201 | **course-service** | `PATCH` | `/api/v1/courses/{id}` | `CourseController.updateCoursePartial` | Bearer JWT | id (path) | `Course` |
| 202 | **course-service** | `PATCH` | `/api/v1/courses/{id}/status` | `CourseController.updateCourseStatus` | Bearer JWT | id (path) | `Course` |
| 203 | **course-service** | `DELETE` | `/api/v1/courses/{id}` | `CourseController.deleteCourse` | Bearer JWT | id (path) | - |
| 204 | **course-service** | `GET` | `/api/v1/courses/{courseId}/students` | `CourseController.getStudents` | Bearer JWT | courseId (path) | - |
| 205 | **course-service** | `POST` | `/api/v1/courses/{courseId}/enroll` | `CourseController.enroll` | Bearer JWT | courseId (path) | - |
| 206 | **course-service** | `GET` | `/api/v1/courses/{courseId}/details` | `CourseDetailsController.getCourseDetails` | Bearer JWT | courseId (path), authorization (header), ipAddress (header) | - |
| 207 | **course-service** | `GET` | `/api/v1/courses/{courseId}/faqs` | `CourseFAQController.getFAQs` | Bearer JWT | courseId (path) | - |
| 208 | **course-service** | `POST` | `/api/v1/courses/{courseId}/faqs` | `CourseFAQController.createFAQ` | Bearer JWT | courseId (path), ipAddress (header) | `CourseFAQDTO` |
| 209 | **course-service** | `PUT` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.updateFAQ` | Bearer JWT | faqId (path), ipAddress (header) | `CourseFAQDTO` |
| 210 | **course-service** | `PATCH` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.updateFAQPartial` | Bearer JWT | faqId (path), ipAddress (header) | `CourseFAQDTO` |
| 211 | **course-service** | `DELETE` | `/api/v1/courses/faqs/{faqId}` | `CourseFAQController.deleteFAQ` | Bearer JWT | faqId (path), ipAddress (header) | - |
| 212 | **course-service** | `GET` | `/api/v1/courses/{courseId}/materials` | `CourseMaterialsController.getMaterials` | Bearer JWT | courseId (path) | - |
| 213 | **course-service** | `POST` | `/api/v1/courses/{courseId}/materials` | `CourseMaterialsController.createMaterial` | Bearer JWT | courseId (path), ipAddress (header) | `CourseMaterialsDTO` |
| 214 | **course-service** | `PUT` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.updateMaterial` | Bearer JWT | materialId (path), ipAddress (header) | `CourseMaterialsDTO` |
| 215 | **course-service** | `PATCH` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.updateMaterialPartial` | Bearer JWT | materialId (path), ipAddress (header) | `CourseMaterialsDTO` |
| 216 | **course-service** | `DELETE` | `/api/v1/courses/materials/{materialId}` | `CourseMaterialsController.deleteMaterial` | Bearer JWT | materialId (path), ipAddress (header) | - |
| 217 | **course-service** | `POST` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.createPreview` | Bearer JWT | courseId (path) | `CoursePreview` |
| 218 | **course-service** | `GET` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.getPreview` | Bearer JWT | courseId (path) | - |
| 219 | **course-service** | `PATCH` | `/api/v1/courses/{courseId}/preview` | `CoursePreviewController.updatePreview` | Bearer JWT | courseId (path) | `UpdatePreviewRequest` |
| 220 | **course-service** | `GET` | `/api/v1/courses/{courseId}/requirements` | `CourseRequirementsController.getRequirements` | Bearer JWT | courseId (path) | - |
| 221 | **course-service** | `POST` | `/api/v1/courses/{courseId}/requirements` | `CourseRequirementsController.createRequirement` | Bearer JWT | courseId (path), ipAddress (header) | `CourseRequirementsDTO` |
| 222 | **course-service** | `PUT` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.updateRequirement` | Bearer JWT | requirementId (path), ipAddress (header) | `CourseRequirementsDTO` |
| 223 | **course-service** | `PATCH` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.updateRequirementPartial` | Bearer JWT | requirementId (path), ipAddress (header) | `CourseRequirementsDTO` |
| 224 | **course-service** | `DELETE` | `/api/v1/courses/requirements/{requirementId}` | `CourseRequirementsController.deleteRequirement` | Bearer JWT | requirementId (path), ipAddress (header) | - |
| 225 | **course-service** | `GET` | `/api/v1/courses/suggestions` | `CourseSearchController.getPredictions` | Bearer JWT | q (query) | - |
| 226 | **course-service** | `GET` | `/api/v1/dashboard/student` | `DashboardController.getStudentDashboard` | Bearer JWT | - | - |
| 227 | **course-service** | `GET` | `/api/v1/dashboard/student/courses` | `DashboardController.getStudentCourses` | Bearer JWT | - | - |
| 228 | **course-service** | `GET` | `/api/v1/dashboard/student/courses/{courseId}` | `DashboardController.getCourseDashboard` | Bearer JWT | courseId (path) | - |
| 229 | **course-service** | `POST` | `/api/v1/enrollments/internal/enroll` | `EnrollmentController.enrollStudentInternal` | Bearer JWT | - | `EnrollmentRequest` |
| 230 | **course-service** | `POST` | `/api/v1/enrollments/free/{courseId}` | `EnrollmentController.enrollStudentFree` | Bearer JWT | courseId (path) | - |
| 231 | **course-service** | `POST` | `/api/v1/enrollments/{courseId}` | `EnrollmentController.enrollStudentDirect` | Bearer JWT | courseId (path) | - |
| 232 | **course-service** | `GET` | `/api/v1/enrollments/check/{courseId}` | `EnrollmentController.checkEnrollment` | Bearer JWT | courseId (path) | - |
| 233 | **course-service** | `GET` | `/api/v1/enrollments/users/{userId}` | `EnrollmentController.getEnrollmentsByUserId` | Bearer JWT | userId (path) | - |
| 234 | **course-service** | `GET` | `/api/v1/enrollments/course/{courseId}/students` | `EnrollmentController.getEnrolledStudentsByCourseId` | Bearer JWT | courseId (path) | - |
| 235 | **course-service** | `GET` | `/api/v1/courses/{courseId}/outcomes` | `LearningOutcomesController.getOutcomes` | Bearer JWT | courseId (path) | - |
| 236 | **course-service** | `POST` | `/api/v1/courses/{courseId}/outcomes` | `LearningOutcomesController.createOutcome` | Bearer JWT | courseId (path), ipAddress (header) | `LearningOutcomesDTO` |
| 237 | **course-service** | `PUT` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.updateOutcome` | Bearer JWT | outcomeId (path), ipAddress (header) | `LearningOutcomesDTO` |
| 238 | **course-service** | `PATCH` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.updateOutcomePartial` | Bearer JWT | outcomeId (path), ipAddress (header) | `LearningOutcomesDTO` |
| 239 | **course-service** | `DELETE` | `/api/v1/courses/outcomes/{outcomeId}` | `LearningOutcomesController.deleteOutcome` | Bearer JWT | outcomeId (path), ipAddress (header) | - |
| 240 | **course-service** | `POST` | `/api/v1/sections/{sectionId}/lectures` | `LectureController.createLecture` | Bearer JWT | sectionId (path) | `Lecture` |
| 241 | **course-service** | `PATCH` | `/api/v1/sections/{sectionId}/lectures/{lectureId}` | `LectureController.updateLecture` | Bearer JWT | sectionId (path), lectureId (path) | `Lecture` |
| 242 | **course-service** | `DELETE` | `/api/v1/sections/{sectionId}/lectures/{lectureId}` | `LectureController.deleteLecture` | Bearer JWT | sectionId (path), lectureId (path) | - |
| 243 | **course-service** | `GET` | `/api/v1/sections/{sectionId}/lectures` | `LectureController.getLectures` | Bearer JWT | sectionId (path) | - |
| 244 | **course-service** | `GET` | `/api/v1/sections/lectures/{lectureId}` | `LectureController.getLecture` | Bearer JWT | lectureId (path) | - |
| 245 | **course-service** | `POST` | `/api/v1/live-classes/{liveClassId}/attendance/join` | `LiveClassAttendanceController.joinLiveClass` | Bearer JWT | liveClassId (path) | - |
| 246 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/attendance/leave` | `LiveClassAttendanceController.leaveLiveClass` | Bearer JWT | liveClassId (path) | - |
| 247 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance/me` | `LiveClassAttendanceController.getMyAttendance` | Bearer JWT | liveClassId (path) | - |
| 248 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance` | `LiveClassAttendanceController.getAttendanceByLiveClass` | Bearer JWT | liveClassId (path) | - |
| 249 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/attendance/summary` | `LiveClassAttendanceController.getAttendanceSummary` | Bearer JWT | liveClassId (path) | - |
| 250 | **course-service** | `POST` | `/api/v1/live-classes` | `LiveClassController.createLiveClass` | Bearer JWT | - | `LiveClassRequest` |
| 251 | **course-service** | `PUT` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.updateLiveClass` | Bearer JWT | liveClassId (path) | `LiveClassRequest` |
| 252 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.getLiveClassById` | Bearer JWT | liveClassId (path) | - |
| 253 | **course-service** | `GET` | `/api/v1/live-classes/course/{courseId}` | `LiveClassController.getLiveClassesByCourse` | Bearer JWT | courseId (path) | - |
| 254 | **course-service** | `GET` | `/api/v1/live-classes/section/{sectionId}` | `LiveClassController.getLiveClassesBySection` | Bearer JWT | sectionId (path) | - |
| 255 | **course-service** | `GET` | `/api/v1/live-classes/course/{courseId}/upcoming` | `LiveClassController.getUpcomingLiveClassesByCourse` | Bearer JWT | courseId (path) | - |
| 256 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/start` | `LiveClassController.startLiveClass` | Bearer JWT | liveClassId (path) | - |
| 257 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/complete` | `LiveClassController.completeLiveClass` | Bearer JWT | liveClassId (path) | `LiveClassCompleteRequest` |
| 258 | **course-service** | `PATCH` | `/api/v1/live-classes/{liveClassId}/cancel` | `LiveClassController.cancelLiveClass` | Bearer JWT | liveClassId (path) | - |
| 259 | **course-service** | `DELETE` | `/api/v1/live-classes/{liveClassId}` | `LiveClassController.deleteLiveClass` | Bearer JWT | liveClassId (path) | - |
| 260 | **course-service** | `GET` | `/api/v1/live-classes/{liveClassId}/join` | `LiveClassController.joinLiveClass` | Bearer JWT | liveClassId (path) | - |
| 261 | **course-service** | `POST` | `/api/v1/progress/lectures/{lectureId}/start` | `ProgressController.startLecture` | Bearer JWT | lectureId (path) | - |
| 262 | **course-service** | `PATCH` | `/api/v1/progress/lectures/{lectureId}` | `ProgressController.updateProgress` | Bearer JWT | lectureId (path) | `LectureProgressRequest` |
| 263 | **course-service** | `PATCH` | `/api/v1/progress/lectures/{lectureId}/complete` | `ProgressController.completeLecture` | Bearer JWT | lectureId (path) | - |
| 264 | **course-service** | `GET` | `/api/v1/progress/lectures/{lectureId}` | `ProgressController.getLectureProgress` | Bearer JWT | lectureId (path) | - |
| 265 | **course-service** | `GET` | `/api/v1/progress/courses/{courseId}` | `ProgressController.getCourseProgress` | Bearer JWT | courseId (path) | - |
| 266 | **course-service** | `GET` | `/api/v1/progress/courses/{courseId}/resume` | `ProgressController.resumeLearning` | Bearer JWT | courseId (path) | - |
| 267 | **course-service** | `GET` | `/api/v1/banners` | `PublicBannerController.getActiveBanners` | Public | - | - |
| 268 | **course-service** | `GET` | `/api/v1/banners/target/{targetType}` | `PublicBannerController.getActiveBannersByTargetType` | Public | targetType (path) | - |
| 269 | **course-service** | `POST` | `/api/v1/banners/{id}/impression` | `PublicBannerController.trackImpression` | Public | id (path) | - |
| 270 | **course-service** | `POST` | `/api/v1/banners/{id}/click` | `PublicBannerController.trackClick` | Public | id (path) | - |
| 271 | **course-service** | `POST` | `/api/v1/banners/{id}/conversion` | `PublicBannerController.trackConversion` | Public | id (path) | - |
| 272 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/student` | `QuizAttemptController.getStudentQuiz` | Bearer JWT | quizId (path) | - |
| 273 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/student/questions` | `QuizAttemptController.getStudentQuizWithQuestions` | Bearer JWT | quizId (path) | - |
| 274 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts` | `QuizAttemptController.startQuizAttempt` | Bearer JWT | quizId (path) | - |
| 275 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts/current` | `QuizAttemptController.getCurrentAttempt` | Bearer JWT | quizId (path) | - |
| 276 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/answers` | `QuizAttemptController.submitAnswer` | Bearer JWT | quizId (path), attemptId (path) | `AnswerRequest` |
| 277 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/submit` | `QuizAttemptController.submitQuizAttempt` | Bearer JWT | quizId (path), attemptId (path) | - |
| 278 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts/{attemptId}/result` | `QuizAttemptController.getAttemptResult` | Bearer JWT | quizId (path), attemptId (path) | - |
| 279 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}/attempts` | `QuizAttemptController.getStudentAttempts` | Bearer JWT | quizId (path) | - |
| 280 | **course-service** | `POST` | `/api/v1/quizzes` | `QuizController.createQuiz` | Bearer JWT | - | `QuizRequest` |
| 281 | **course-service** | `PUT` | `/api/v1/quizzes/{quizId}` | `QuizController.updateQuiz` | Bearer JWT | quizId (path) | `QuizRequest` |
| 282 | **course-service** | `GET` | `/api/v1/quizzes/{quizId}` | `QuizController.getQuiz` | Bearer JWT | quizId (path) | - |
| 283 | **course-service** | `DELETE` | `/api/v1/quizzes/{quizId}` | `QuizController.deleteQuiz` | Bearer JWT | quizId (path) | - |
| 284 | **course-service** | `PATCH` | `/api/v1/quizzes/{quizId}/publish` | `QuizController.publishQuiz` | Bearer JWT | quizId (path) | - |
| 285 | **course-service** | `PATCH` | `/api/v1/quizzes/{quizId}/unpublish` | `QuizController.unpublishQuiz` | Bearer JWT | quizId (path) | - |
| 286 | **course-service** | `GET` | `/api/v1/quizzes/course/{courseId}` | `QuizController.getQuizzesByCourse` | Bearer JWT | courseId (path) | - |
| 287 | **course-service** | `GET` | `/api/v1/quizzes/section/{sectionId}` | `QuizController.getQuizzesBySection` | Bearer JWT | sectionId (path) | - |
| 288 | **course-service** | `GET` | `/api/v1/quizzes/course/{courseId}/published` | `QuizController.getPublishedQuizzesByCourse` | Bearer JWT | courseId (path) | - |
| 289 | **course-service** | `POST` | `/api/v1/quizzes/{quizId}/questions` | `QuizController.addQuestion` | Bearer JWT | quizId (path) | `QuestionRequest` |
| 290 | **course-service** | `PUT` | `/api/v1/quizzes/questions/{questionId}` | `QuizController.updateQuestion` | Bearer JWT | questionId (path) | `QuestionRequest` |
| 291 | **course-service** | `DELETE` | `/api/v1/quizzes/questions/{questionId}` | `QuizController.deleteQuestion` | Bearer JWT | questionId (path) | - |
| 292 | **course-service** | `POST` | `/api/v1/courses/{courseId}/sections` | `SectionController.createSection` | Bearer JWT | courseId (path) | `Section` |
| 293 | **course-service** | `GET` | `/api/v1/courses/{courseId}/sections` | `SectionController.getSections` | Bearer JWT | courseId (path) | - |
| 294 | **course-service** | `GET` | `/api/v1/courses/sections/{sectionId}` | `SectionController.getSection` | Bearer JWT | sectionId (path) | - |
| 295 | **course-service** | `PATCH` | `/api/v1/courses/sections/{sectionId}` | `SectionController.updateSection` | Bearer JWT | sectionId (path) | `Section` |
| 296 | **course-service** | `DELETE` | `/api/v1/courses/sections/{sectionId}` | `SectionController.deleteSection` | Bearer JWT | sectionId (path) | - |
| 297 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/announcements` | `AnnouncementController.createAnnouncement` | Bearer JWT | id (path), courseId (path) | `AnnouncementRequest` |
| 298 | **instructor-service** | `PATCH` | `/api/v1/instructors/{instructorId}/content/{contentId}/publish` | `ContentController.publishContent` | Bearer JWT | instructorId (path), contentId (path) | `PublishRequest` |
| 299 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses` | `CourseController.createCourse` | Bearer JWT | id (path), Authorization (header) | `CourseRequestDTO` |
| 300 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses` | `CourseController.getCoursesByInstructor` | Bearer JWT | id (path) | - |
| 301 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.getCourseById` | Bearer JWT | id (path), courseId (path) | - |
| 302 | **instructor-service** | `PUT` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.updateCourse` | Bearer JWT | id (path), courseId (path) | `CourseRequestDTO` |
| 303 | **instructor-service** | `DELETE` | `/api/v1/instructors/{id}/courses/{courseId}` | `CourseController.deleteCourse` | Bearer JWT | id (path), courseId (path) | - |
| 304 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/students/{studentId}` | `CourseController.getStudentProgress` | Bearer JWT | id (path), courseId (path), studentId (path) | - |
| 305 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/grades` | `CourseController.assignOrUpdateGrade` | Bearer JWT | id (path), courseId (path) | `GradeRequestDTO` |
| 306 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/grades` | `CourseController.getGradesByCourse` | Bearer JWT | id (path), courseId (path) | - |
| 307 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/courses/{courseId}/analytics` | `CourseController.getCourseAnalytics` | Bearer JWT | id (path), courseId (path) | - |
| 308 | **instructor-service** | `POST` | `/api/v1/instructors/{id}/courses/{courseId}/messages` | `CourseMessageController.sendMessage` | Bearer JWT | id (path), courseId (path) | `CourseMessageRequest` |
| 309 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/dashboard` | `DashboardController.getInstructorDashboard` | Bearer JWT | id (path) | - |
| 310 | **instructor-service** | `GET` | `/api/v1/instructors/{id}/earnings` | `DashboardController.getInstructorEarnings` | Bearer JWT | id (path) | - |
| 311 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules` | `ModuleController.addModule` | Bearer JWT | instructorId (path), courseId (path) | `ModuleRequest` |
| 312 | **instructor-service** | `PUT` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/{moduleId}` | `ModuleController.updateModule` | Bearer JWT | instructorId (path), courseId (path), moduleId (path) | `ModuleRequest` |
| 313 | **instructor-service** | `DELETE` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/{moduleId}` | `ModuleController.deleteModule` | Bearer JWT | instructorId (path), courseId (path), moduleId (path) | - |
| 314 | **instructor-service** | `POST` | `/api/v1/instructors/{instructorId}/courses/{courseId}/modules/upload` | `ModuleController.uploadResource` | Bearer JWT | instructorId (path), courseId (path), file (query), type (query) | MultipartForm |
| 315 | **instructor-service** | `GET` | `/api/v1/courses/{courseId}` | `PublicCourseController.getCourseById` | Bearer JWT | courseId (path) | - |
| 316 | **notification-service** | `POST` | `/api/v1/admin/broadcast` | `AdminNotificationController.broadcast` | Bearer JWT | - | `BroadcastRequest` |
| 317 | **notification-service** | `POST` | `/api/v1/admin/reprocess-dlq` | `AdminNotificationController.reprocessDlq` | Bearer JWT | - | - |
| 318 | **notification-service** | `GET` | `/api/v1/admin/system-health` | `AdminNotificationController.getSystemHealth` | Bearer JWT | - | - |
| 319 | **notification-service** | `PUT` | `/api/v1/admin/settings/notifications` | `AdminNotificationController.updateSettings` | Bearer JWT | - | `NotificationSettingsRequest` |
| 320 | **notification-service** | `POST` | `/api/v1/announcements` | `AnnouncementController.createAnnouncement` | Bearer JWT | - | `CreateAnnouncementRequest` |
| 321 | **notification-service** | `GET` | `/api/v1/announcements/course/{courseId}/detailed` | `AnnouncementController.getDetailedAnnouncements` | Bearer JWT | courseId (path) | - |
| 322 | **notification-service** | `POST` | `/api/v1/assignments/reminder` | `AssignmentReminderController.sendReminder` | Bearer JWT | - | `AssignmentReminderRequest` |
| 323 | **notification-service** | `POST` | `/api/v1/certificates/notify` | `CertificateNotifyController.notifyUsers` | Bearer JWT | - | `CertificateNotifyRequest` |
| 324 | **notification-service** | `POST` | `/api/v1/notifications/course/{courseId}` | `CourseNotificationController.notifyCourse` | Bearer JWT | courseId (path) | `CourseNotificationRequest` |
| 325 | **notification-service** | `POST` | `/api/v1/device-tokens` | `DeviceTokenController.registerDeviceToken` | Bearer JWT | userId (header) | `DeviceTokenRequest` |
| 326 | **notification-service** | `POST` | `/api/v1/notifications/instructor/{instructorId}` | `InstructorNotificationController.notifyInstructor` | Bearer JWT | instructorId (path) | `InstructorNotificationRequest` |
| 327 | **notification-service** | `POST` | `/api/v1/live-class/reminder` | `LiveClassReminderController.sendReminder` | Bearer JWT | - | `LiveClassReminderRequest` |
| 328 | **notification-service** | `POST` | `/api/v1/notifications` | `NotificationController.createNotification` | Bearer JWT | - | `CreateNotificationRequest` |
| 329 | **notification-service** | `POST` | `/api/v1/notifications/bulk` | `NotificationController.createBulkNotifications` | Bearer JWT | - | `BulkNotificationRequest` |
| 330 | **notification-service** | `GET` | `/api/v1/notifications/{id}` | `NotificationController.getNotificationById` | Bearer JWT | id (path) | - |
| 331 | **notification-service** | `GET` | `/api/v1/notifications` | `NotificationController.getAllNotifications` | Bearer JWT | - | - |
| 332 | **notification-service** | `GET` | `/api/v1/notifications/user/{userId}` | `NotificationController.getNotificationsByUserId` | Bearer JWT | userId (path) | - |
| 333 | **notification-service** | `GET` | `/api/v1/notifications/user/{userId}/combined` | `NotificationController.getCombinedUserNotifications` | Bearer JWT | userId (path) | - |
| 334 | **notification-service** | `PUT` | `/api/v1/notifications/{id}/read` | `NotificationController.markAsRead` | Bearer JWT | id (path) | - |
| 335 | **notification-service** | `DELETE` | `/api/v1/notifications/{id}` | `NotificationController.deleteNotification` | Bearer JWT | id (path) | - |
| 336 | **notification-service** | `POST` | `/api/v1/notifications/mark-all-read` | `NotificationController.markAllNotificationsRead` | Bearer JWT | - | - |
| 337 | **notification-service** | `PUT` | `/api/v1/notifications/mark-all-read` | `NotificationController.markAllNotificationsReadPut` | Bearer JWT | - | - |
| 338 | **notification-service** | `POST` | `/api/v1/notifications/{id}/retry` | `NotificationController.retryNotification` | Bearer JWT | id (path) | - |
| 339 | **notification-service** | `GET` | `/api/v1/preferences` | `PreferenceController.getPreferences` | Bearer JWT | - | - |
| 340 | **notification-service** | `PUT` | `/api/v1/preferences` | `PreferenceController.updatePreferences` | Bearer JWT | - | `UpdatePreferenceRequest` |
| 341 | **notification-service** | `POST` | `/api/v1/push/send` | `PushNotificationController.sendToUsers` | Bearer JWT | - | `PushNotificationRequest` |
| 342 | **notification-service** | `POST` | `/api/v1/push/topic` | `PushNotificationController.sendToTopic` | Bearer JWT | - | `PushNotificationRequest` |
| 343 | **notification-service** | `POST` | `/api/v1/push/broadcast` | `PushNotificationController.broadcast` | Bearer JWT | - | `PushNotificationRequest` |
| 344 | **notification-service** | `GET` | `/api/v1/security/verify-activity` | `SecurityVerificationController.verifyActivity` | Bearer JWT | token (query) | - |
| 345 | **notification-service** | `POST` | `/api/v1/security/confirm-activity` | `SecurityVerificationController.confirmActivity` | Bearer JWT | token (query), device (query), os (query) | - |
| 346 | **notification-service** | `POST` | `/api/v1/security/report-compromised` | `SecurityVerificationController.reportCompromised` | Bearer JWT | token (query) | - |
| 347 | **notification-service** | `GET` | `/api/v1/system/health` | `SystemController.health` | Bearer JWT | - | - |
| 348 | **notification-service** | `POST` | `/api/v1/templates` | `TemplateController.createTemplate` | Bearer JWT | - | `TemplateRequest` |
| 349 | **notification-service** | `GET` | `/api/v1/templates` | `TemplateController.getTemplates` | Bearer JWT | page (query), size (query), channel (query), active (query) | - |
| 350 | **notification-service** | `PUT` | `/api/v1/templates/{id}` | `TemplateController.updateTemplate` | Bearer JWT | id (path) | `TemplateRequest` |
| 351 | **notification-service** | `DELETE` | `/api/v1/templates/{id}` | `TemplateController.deleteTemplate` | Bearer JWT | id (path) | - |
| 352 | **notification-service** | `GET` | `/api/v1/users/me/notifications` | `UserNotificationController.getMyNotifications` | Bearer JWT | - | - |
| 353 | **notification-service** | `GET` | `/api/v1/users/me/unread` | `UserNotificationController.getUnreadNotifications` | Bearer JWT | - | - |
| 354 | **notification-service** | `PUT` | `/api/v1/users/me/read/{id}` | `UserNotificationController.markAsRead` | Bearer JWT | id (path) | - |
| 355 | **notification-service** | `PUT` | `/api/v1/users/me/read-all` | `UserNotificationController.markAllAsRead` | Bearer JWT | - | - |
| 356 | **notification-service** | `GET` | `/api/v1/users/me/count` | `UserNotificationController.getUnreadCount` | Bearer JWT | - | - |
| 357 | **order-service** | `POST` | `/api/v1/orders/create` | `OrderController.createOrder` | Bearer JWT | - | `CreateOrderRequest` |
| 358 | **order-service** | `GET` | `/api/v1/orders/{orderId}` | `OrderController.getOrder` | Bearer JWT | orderId (path) | - |
| 359 | **order-service** | `GET` | `/api/v1/orders` | `OrderController.getAllOrders` | Bearer JWT | - | - |
| 360 | **order-service** | `GET` | `/api/v1/orders/admin` | `OrderController.getAllOrdersForAdmin` | Bearer JWT | - | - |
| 361 | **order-service** | `GET` | `/api/v1/orders/analytics` | `OrderController.getOrderAnalytics` | Bearer JWT | - | - |
| 362 | **order-service** | `GET` | `/api/v1/orders/user/{userId}` | `OrderController.getUserOrders` | Bearer JWT | userId (path) | - |
| 363 | **order-service** | `PUT` | `/api/v1/orders/{orderId}/status` | `OrderController.updateStatus` | Bearer JWT | orderId (path), status (query) | - |
| 364 | **order-service** | `DELETE` | `/api/v1/orders/{orderId}/cancel` | `OrderController.cancelOrder` | Bearer JWT | orderId (path) | - |
| 365 | **order-service** | `POST` | `/api/v1/orders/{orderId}/refund` | `OrderController.refund` | Bearer JWT | orderId (path) | - |
| 366 | **payment-service** | `GET` | `/api/v1/payments` | `PaymentController.getAllPayments` | Bearer JWT | - | - |
| 367 | **payment-service** | `GET` | `/api/v1/payments/revenue` | `PaymentController.getRevenueReport` | Bearer JWT | - | - |
| 368 | **payment-service** | `POST` | `/api/v1/payments/create` | `PaymentController.createPayment` | Bearer JWT | - | `PaymentRequest` |
| 369 | **payment-service** | `POST` | `/api/v1/payments/create-and-pay` | `PaymentController.createAndPay` | Bearer JWT | - | `PaymentRequest` |
| 370 | **payment-service** | `GET` | `/api/v1/payments/checkout/{txnId}` | `PaymentController.checkoutByTxnId` | Bearer JWT | txnId (path) | - |
| 371 | **payment-service** | `GET` | `/api/v1/payments/callback/success` | `PaymentController.successCallbackInfo` | Bearer JWT | - | - |
| 372 | **payment-service** | `GET` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallbackInfo` | Bearer JWT | - | - |
| 373 | **payment-service** | `POST` | `/api/v1/payments/callback/success` | `PaymentController.successCallback` | Bearer JWT | params (query) | - |
| 374 | **payment-service** | `POST` | `/api/v1/payments/callback/success` | `PaymentController.successCallbackJson` | Bearer JWT | - | `PaymentCallbackRequest` |
| 375 | **payment-service** | `POST` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallback` | Bearer JWT | params (query) | - |
| 376 | **payment-service** | `POST` | `/api/v1/payments/callback/failure` | `PaymentController.failureCallbackJson` | Bearer JWT | - | `PaymentCallbackRequest` |
| 377 | **payment-service** | `POST` | `/api/v1/payments/verify` | `PaymentController.verifyPayment` | Bearer JWT | - | `PaymentVerifyRequest` |
| 378 | **payment-service** | `POST` | `/api/v1/payments/payu/verify` | `PaymentController.verifyPaymentGateway` | Bearer JWT | var1 (query) | - |
| 379 | **payment-service** | `POST` | `/api/v1/payments/payu/check-payment` | `PaymentController.checkPaymentGateway` | Bearer JWT | var1 (query) | - |
| 380 | **payment-service** | `POST` | `/api/v1/payments/payu/tdr` | `PaymentController.getTdrGateway` | Bearer JWT | var1 (query) | - |
| 381 | **payment-service** | `POST` | `/api/v1/payments/payu/transaction-details` | `PaymentController.getTransactionDetailsGateway` | Bearer JWT | var1 (query), var2 (query) | - |
| 382 | **payment-service** | `POST` | `/api/v1/payments/payu/payment-links` | `PaymentController.createPaymentLink` | Bearer JWT | - | `PaymentLinkCreateRequest` |
| 383 | **payment-service** | `POST` | `/api/v1/payments/payu/consent-checkout` | `PaymentController.payuConsentCheckout` | Bearer JWT | - | `PayUConsentCheckoutRequest` |
| 384 | **payment-service** | `POST` | `/api/v1/payments/refund` | `PaymentController.initiateRefund` | Bearer JWT | - | `RefundRequest` |
| 385 | **payment-service** | `GET` | `/api/v1/payments/instructor/{instructorId}/courses/{courseId}/payments` | `PaymentController.listCoursePaymentsForInstructor` | Bearer JWT | instructorId (path), courseId (path) | - |
| 386 | **payment-service** | `GET` | `/api/v1/payments/{txnId}/refund-status` | `PaymentController.getRefundStatus` | Bearer JWT | txnId (path) | - |
| 387 | **payment-service** | `GET` | `/api/v1/payments/{txnId}/invoice-json` | `PaymentController.getInvoiceJson` | Bearer JWT | txnId (path) | - |
| 388 | **payment-service** | `POST` | `/test/courses` | `TestCourseController.createCourse` | Bearer JWT | - | `CourseCreateRequest` |
| 389 | **payment-service** | `GET` | `/test/courses` | `TestCourseController.listCourses` | Bearer JWT | - | - |
| 390 | **payment-service** | `GET` | `/test/courses/{courseId}` | `TestCourseController.getCourse` | Bearer JWT | courseId (path) | - |
| 391 | **review-service** | `GET` | `/api/v1/admin/reviews` | `AdminReviewController.getAllReviews` | Bearer JWT | - | - |
| 392 | **review-service** | `GET` | `/api/v1/admin/reviews/{reviewUuid}` | `AdminReviewController.getReviewById` | Bearer JWT | reviewUuid (path) | - |
| 393 | **review-service** | `PATCH` | `/api/v1/admin/reviews/{reviewUuid}/hide` | `AdminReviewController.hideReview` | Bearer JWT | reviewUuid (path) | - |
| 394 | **review-service** | `PATCH` | `/api/v1/admin/reviews/{reviewUuid}/unhide` | `AdminReviewController.unhideReview` | Bearer JWT | reviewUuid (path) | - |
| 395 | **review-service** | `DELETE` | `/api/v1/admin/reviews/{reviewUuid}` | `AdminReviewController.deleteReview` | Bearer JWT | reviewUuid (path) | - |
| 396 | **review-service** | `POST` | `/api/v1/reviews` | `ReviewController.createReview` | Bearer JWT | - | `CreateReviewRequest` |
| 397 | **review-service** | `PUT` | `/api/v1/reviews/{reviewId}` | `ReviewController.updateReview` | Bearer JWT | reviewId (path) | `UpdateReviewRequest` |
| 398 | **review-service** | `DELETE` | `/api/v1/reviews/{reviewId}` | `ReviewController.deleteReview` | Bearer JWT | reviewId (path) | - |
| 399 | **review-service** | `GET` | `/api/v1/reviews/{reviewId}` | `ReviewController.getReviewById` | Bearer JWT | reviewId (path) | - |
| 400 | **review-service** | `GET` | `/api/v1/reviews/my/course/{courseId}` | `ReviewController.getMyReviewForCourse` | Bearer JWT | courseId (path) | - |
| 401 | **review-service** | `GET` | `/api/v1/reviews/course/{courseId}` | `ReviewController.getCourseReviews` | Bearer JWT | courseId (path) | - |
| 402 | **review-service** | `GET` | `/api/v1/reviews/course/{courseId}/summary` | `ReviewController.getCourseRatingSummary` | Bearer JWT | courseId (path) | - |
| 403 | **user-service** | `GET` | `/api/v1/admin/instructors` | `AdminInstructorController.getAllInstructors` | Bearer JWT | - | - |
| 404 | **user-service** | `GET` | `/api/v1/admin/instructors/applications` | `AdminInstructorController.getAllInstructorApplications` | Bearer JWT | status (query), page (query), size (query) | - |
| 405 | **user-service** | `GET` | `/api/v1/admin/instructors/applications/{applicationId}` | `AdminInstructorController.getApplicationById` | Bearer JWT | applicationId (path) | - |
| 406 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/approve` | `AdminInstructorController.approveInstructorApplication` | Bearer JWT | applicationId (path), userAuthorization (header), serviceAuthorization (header) | - |
| 407 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/reject` | `AdminInstructorController.rejectInstructorApplication` | Bearer JWT | applicationId (path), reason (query), userAuthorization (header), serviceAuthorization (header) | `String>` |
| 408 | **user-service** | `PUT` | `/api/v1/admin/instructors/applications/{applicationId}/request-info` | `AdminInstructorController.requestAdditionalInfo` | Bearer JWT | applicationId (path), info (query), userAuthorization (header), serviceAuthorization (header) | `String>` |
| 409 | **user-service** | `GET` | `/api/v1/admin/instructors/applications/{applicationId}/documents/{docType}` | `AdminInstructorController.getApplicantDocument` | Bearer JWT | applicationId (path), docType (path), userAuthorization (header), serviceAuthorization (header) | - |
| 410 | **user-service** | `POST` | `/api/v1/users/email/change-request` | `EmailChangeController.initiateEmailChange` | Bearer JWT | - | `EmailChangeRequestDto` |
| 411 | **user-service** | `POST` | `/api/v1/users/email/verify-old` | `EmailChangeController.verifyOldEmail` | Bearer JWT | - | `VerifyOldEmailDto` |
| 412 | **user-service** | `POST` | `/api/v1/users/email/verify-new` | `EmailChangeController.verifyNewEmail` | Bearer JWT | - | `VerifyNewEmailDto` |
| 413 | **user-service** | `POST` | `/api/v1/users/email/resend-otp` | `EmailChangeController.resendEmailChangeOtp` | Bearer JWT | - | `ResendEmailChangeOtpDto` |
| 414 | **user-service** | `GET` | `/api/v1/users/email/change-request/{sessionId}` | `EmailChangeController.getEmailChangeSession` | Bearer JWT | sessionId (path) | - |
| 415 | **user-service** | `GET` | `/api/v1/instructors/subjects` | `InstructorController.getTeachingSubjects` | Bearer JWT | - | - |
| 416 | **user-service** | `GET` | `/api/v1/instructors/applications/me` | `InstructorController.getApplicationStatus` | Bearer JWT | - | - |
| 417 | **user-service** | `POST` | `/api/v1/instructors/applications/draft` | `InstructorController.saveDraft` | Bearer JWT | - | `InstructorApplyRequest` |
| 418 | **user-service** | `POST` | `/api/v1/instructors/applications/documents/{docType}` | `InstructorController.uploadDocument` | Bearer JWT | docType (path), file (query) | MultipartForm |
| 419 | **user-service** | `DELETE` | `/api/v1/instructors/applications/documents/{docType}` | `InstructorController.removeDocument` | Bearer JWT | docType (path) | - |
| 420 | **user-service** | `POST` | `/api/v1/instructors/applications` | `InstructorController.applyForInstructor` | Bearer JWT | subject (query), contentType (query), specialization (query), experience (query), bio (query), phone (query), linkedIn (query), linkedinUrl (query), website (query), websiteUrl (query) | MultipartForm |
| 421 | **user-service** | `POST` | `/api/v1/instructors/applications` | `InstructorController.applyForInstructorJson` | Bearer JWT | - | `InstructorApplyRequest` |
| 422 | **user-service** | `GET` | `/api/v1/instructors/applications/{applicationId}/documents/{docType}` | `InstructorController.getDocument` | Bearer JWT | applicationId (path), docType (path) | - |
| 423 | **user-service** | `GET` | `/api/v1/instructors/profile` | `InstructorProfileController.getMyInstructorProfile` | Bearer JWT | - | - |
| 424 | **user-service** | `GET` | `/api/v1/instructors/profile` | `InstructorProfileController.updateInstructorProfile` | Bearer JWT | - | `UpdateUserProfileRequest` |
| 425 | **user-service** | `GET` | `/api/v1/instructors/profile/photo` | `InstructorProfileController.uploadInstructorPhoto` | Bearer JWT | file (query), photo (query) | MultipartForm |
| 426 | **user-service** | `DELETE` | `/api/v1/instructors/profile/photo` | `InstructorProfileController.deleteInstructorPhoto` | Bearer JWT | - | - |
| 427 | **user-service** | `GET` | `/api/v1/instructors/profile/cover-photo` | `InstructorProfileController.uploadInstructorCoverPhoto` | Bearer JWT | file (query), coverPhoto (query) | MultipartForm |
| 428 | **user-service** | `DELETE` | `/api/v1/instructors/profile/cover-photo` | `InstructorProfileController.deleteInstructorCoverPhoto` | Bearer JWT | - | - |
| 429 | **user-service** | `GET` | `/api/v1/instructors/{instructorId}/profile` | `InstructorProfileController.getInstructorProfile` | Bearer JWT | instructorId (path) | - |
| 430 | **user-service** | `POST` | `/api/v1/users/change-password` | `PasswordChangeController.initiatePasswordChange` | Bearer JWT | - | `PasswordChangeDto` |
| 431 | **user-service** | `POST` | `/api/v1/users/change-password/verify-otp` | `PasswordChangeController.verifyPasswordOtp` | Bearer JWT | - | `VerifyPasswordOtpDto` |
| 432 | **user-service** | `POST` | `/api/v1/users/change-password/resend-otp` | `PasswordChangeController.resendPasswordOtp` | Bearer JWT | - | `ResendPasswordOtpDto` |
| 433 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerJson` | Public | profilePhoto (query), file (query), profilePhotoUrl (query) | `RegisterRequest` |
| 434 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerMultipart` | Public | data (query), user (query), body (query), registerRequest (query), profilePhoto (query), file (query), profilePhotoUrl (query) | MultipartForm |
| 435 | **user-service** | `POST` | `/api/v1/auth/register` | `RegistrationController.registerFormUrlEncoded` | Public | profilePhoto (query), file (query), profilePhotoUrl (query) | MultipartForm |
| 436 | **user-service** | `POST` | `/api/v1/auth/register/resend-otp` | `RegistrationController.resendRegistrationOtp` | Public | - | `ResendRegistrationOtpRequest` |
| 437 | **user-service** | `PATCH` | `/api/v1/auth/register/email` | `RegistrationController.changeRegistrationEmail` | Public | - | `ChangeRegistrationEmailRequest` |
| 438 | **user-service** | `POST` | `/api/v1/auth/verify-email` | `RegistrationController.verifyEmail` | Bearer JWT | - | `com.user.register.dto.unified.VerifyOtpRequest` |
| 439 | **user-service** | `GET` | `/api/v1/users/me/sessions` | `SessionController.listSessions` | Bearer JWT | - | - |
| 440 | **user-service** | `DELETE` | `/api/v1/users/me/sessions/{id}` | `SessionController.logoutDevice` | Bearer JWT | id (path) | - |
| 441 | **user-service** | `DELETE` | `/api/v1/users/me/sessions` | `SessionController.logoutAllSessions` | Bearer JWT | - | - |
| 442 | **user-service** | `POST` | `/api/v1/auth/login` | `UnifiedAuthenticationController.login` | Public | - | `LoginRequest` |
| 443 | **user-service** | `POST` | `/api/v1/auth/refresh` | `UnifiedAuthenticationController.refreshToken` | Bearer JWT | authorizationHeader (header) | - |
| 444 | **user-service** | `POST` | `/api/v1/auth/logout` | `UnifiedAuthenticationController.logout` | Bearer JWT | authorizationHeader (header) | `String>` |
| 445 | **user-service** | `POST` | `/api/v1/auth/login/otp/request` | `UnifiedAuthenticationController.requestLoginOtp` | Public | - | `RequestOtpRequest` |
| 446 | **user-service** | `POST` | `/api/v1/auth/login/otp/verify` | `UnifiedAuthenticationController.verifyLoginOtp` | Public | - | `VerifyOtpRequest` |
| 447 | **user-service** | `POST` | `/api/v1/auth/login/otp/resend` | `UnifiedAuthenticationController.resendLoginOtp` | Public | - | `ResendOtpRequest` |
| 448 | **user-service** | `POST` | `/api/v1/auth/password/forgot` | `UnifiedAuthenticationController.forgotPassword` | Bearer JWT | - | `ForgotPasswordRequest` |
| 449 | **user-service** | `POST` | `/api/v1/auth/password/verify-otp` | `UnifiedAuthenticationController.verifyPasswordOtp` | Bearer JWT | - | `VerifyOtpRequest` |
| 450 | **user-service** | `POST` | `/api/v1/auth/password/otp/resend` | `UnifiedAuthenticationController.resendPasswordOtp` | Bearer JWT | - | `ResendOtpRequest` |
| 451 | **user-service** | `POST` | `/api/v1/auth/password/reset` | `UnifiedAuthenticationController.resetPassword` | Bearer JWT | authHeader (header) | `ResetPasswordRequest` |
| 452 | **user-service** | `POST` | `/api/v1/auth/change-password` | `UnifiedAuthenticationController.changePassword` | Bearer JWT | Authorization (header) | `ChangePasswordRequest` |
| 453 | **user-service** | `POST` | `/api/v1/auth/switch-role` | `UnifiedAuthenticationController.switchRole` | Bearer JWT | Authorization (header) | `com.user.register.dto.SwitchRoleRequest` |
| 454 | **user-service** | `POST` | `/api/v1/auth/otp/resend` | `UnifiedAuthenticationController.resendOtpCommon` | Bearer JWT | - | `ResendOtpRequest` |
| 455 | **user-service** | `POST` | `/api/v1/auth/social-login` | `UnifiedAuthenticationController.socialLogin` | Bearer JWT | - | `SocialLoginRequest` |
| 456 | **user-service** | `POST` | `/api/v1/auth/social-login/{provider}` | `UnifiedAuthenticationController.socialLoginWithProvider` | Bearer JWT | provider (path) | `SocialLoginRequest` |
| 457 | **user-service** | `POST` | `/api/v1/auth/oauth/continue` | `UnifiedAuthenticationController.oauthContinue` | Bearer JWT | - | `SocialLoginRequest` |
| 458 | **user-service** | `GET` | `/api/v1/auth/oauth/providers` | `UnifiedAuthenticationController.getOAuthProviders` | Bearer JWT | - | - |
| 459 | **user-service** | `GET` | `/api/v1/users/stats` | `UserController.getUserStats` | Bearer JWT | - | - |
| 460 | **user-service** | `GET` | `/api/v1/users/me` | `UserController.getProfile` | Bearer JWT | - | - |
| 461 | **user-service** | `PUT` | `/api/v1/users/me` | `UserController.updateProfile` | Bearer JWT | - | `UpdateUserProfileRequest` |
| 462 | **user-service** | `GET` | `/api/v1/users/me/photo` | `UserController.uploadProfilePhoto` | Bearer JWT | file (query), photo (query) | MultipartForm |
| 463 | **user-service** | `DELETE` | `/api/v1/users/me/photo` | `UserController.removeProfilePhoto` | Bearer JWT | - | - |
| 464 | **user-service** | `GET` | `/api/v1/users/me/cover-photo` | `UserController.uploadCoverPhoto` | Bearer JWT | file (query), coverPhoto (query) | MultipartForm |
| 465 | **user-service** | `DELETE` | `/api/v1/users/me/cover-photo` | `UserController.removeCoverPhoto` | Bearer JWT | - | - |
| 466 | **user-service** | `POST` | `/api/v1/users/public/upload-photo` | `UserController.uploadPhotoPublic` | Public | file (query) | MultipartForm |
| 467 | **user-service** | `DELETE` | `/api/v1/users/me` | `UserController.deleteAccount` | Bearer JWT | - | - |
| 468 | **user-service** | `GET` | `/api/v1/users` | `UserController.getAllUsers` | Bearer JWT | page (query), size (query) | - |
| 469 | **user-service** | `GET` | `/api/v1/users/{id}` | `UserController.getUserById` | Bearer JWT | id (path) | - |
| 470 | **user-service** | `PUT` | `/api/v1/users/{id}/status` | `UserController.updateUserStatus` | Bearer JWT | id (path) | `String>` |
| 471 | **user-service** | `DELETE` | `/api/v1/users/{id}` | `UserController.deleteUser` | Bearer JWT | id (path) | - |
| 472 | **wishlist-service** | `POST` | `/api/v1/wishlist` | `WishlistController.add` | Bearer JWT | - | `WishlistCreateRequest` |
| 473 | **wishlist-service** | `GET` | `/api/v1/wishlist` | `WishlistController.get` | Bearer JWT | - | - |
| 474 | **wishlist-service** | `GET` | `/api/v1/wishlist/{wishlistId}` | `WishlistController.getById` | Bearer JWT | wishlistId (path) | - |
| 475 | **wishlist-service** | `GET` | `/api/v1/wishlist/check/{courseId}` | `WishlistController.contains` | Bearer JWT | courseId (path) | - |
| 476 | **wishlist-service** | `POST` | `/api/v1/wishlist/{courseId}/move-to-cart` | `WishlistController.moveToCart` | Bearer JWT | courseId (path) | - |
| 477 | **wishlist-service** | `DELETE` | `/api/v1/wishlist/{courseId}` | `WishlistController.remove` | Bearer JWT | courseId (path) | - |
| 478 | **wishlist-service** | `DELETE` | `/api/v1/wishlist` | `WishlistController.clear` | Bearer JWT | - | - |

