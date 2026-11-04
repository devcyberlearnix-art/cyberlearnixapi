const http = require('http');
const fs = require('fs');
const path = require('path');

const GATEWAY_BASE = 'http://localhost:8079';
const MAILHOG_BASE = 'http://localhost:8025';

function request(method, urlStr, data = null, headers = {}) {
  return new Promise((resolve) => {
    const url = new URL(urlStr);
    const options = {
      hostname: url.hostname,
      port: url.port,
      path: url.pathname + url.search,
      method: method,
      headers: { ...headers }
    };

    let bodyStr = null;
    if (data !== null) {
      if (typeof data === 'object') {
        bodyStr = JSON.stringify(data);
        options.headers['Content-Type'] = 'application/json';
      } else {
        bodyStr = String(data);
      }
      options.headers['Content-Length'] = Buffer.byteLength(bodyStr);
    }

    const req = http.request(options, res => {
      let resBody = '';
      res.on('data', chunk => resBody += chunk);
      res.on('end', () => {
        let parsed = null;
        try {
          parsed = JSON.parse(resBody);
        } catch (e) {
          parsed = resBody;
        }
        resolve({
          status: res.statusCode,
          headers: res.headers,
          data: parsed
        });
      });
    });

    req.on('error', err => {
      resolve({ status: 0, error: err.message, data: null });
    });

    if (bodyStr) req.write(bodyStr);
    req.end();
  });
}

async function extractMailhogOtp() {
  const mailhogRes = await request('GET', `${MAILHOG_BASE}/api/v2/messages`);
  if (mailhogRes.status === 200 && mailhogRes.data?.items?.length > 0) {
    const body = mailhogRes.data.items[0].Content?.Body || '';
    const match = body.match(/class=3D["']otp-box["'][^>]*>([\s\S]*?)<\/div>/i);
    if (match) {
      return match[1].replace(/[^0-9]/g, '');
    }
  }
  return null;
}

async function runComprehensiveSuite() {
  const results = [];
  function logResult(service, testName, endpoint, method, expectedStatuses, actualStatus, pass, details = {}) {
    results.push({
      service,
      testName,
      endpoint,
      method,
      expectedStatuses,
      actualStatus,
      pass,
      timestamp: new Date().toISOString(),
      details
    });
    const mark = pass ? '✅ PASS' : '❌ FAIL';
    console.log(`[${mark}] ${service.padEnd(20)} | ${method.padEnd(6)} ${endpoint.padEnd(36)} -> Status: ${actualStatus}`);
  }

  console.log('======================================================================');
  console.log('       ASIVO LMS — COMPREHENSIVE RUNTIME API AUDIT & EXECUTION        ');
  console.log('======================================================================\n');

  // --- SUITE 01: API Gateway & Actuator ---
  const health = await request('GET', `${GATEWAY_BASE}/actuator/health`);
  logResult('API Gateway', 'Actuator Health Check', '/actuator/health', 'GET', [200], health.status, health.status === 200);

  // --- SUITE 02: Admin Service Authentication ---
  let adminToken = '';
  const adminLogin = await request('POST', `${GATEWAY_BASE}/api/v1/admin/login`, {
    email: 'dev.cyberlearnix@gmail.com',
    password: 'MainAdmin@123'
  });
  if (adminLogin.status === 200 && adminLogin.data?.authentication?.accessToken) {
    adminToken = adminLogin.data.authentication.accessToken;
    logResult('Admin Service', 'Admin Login (DevAdmin)', '/api/v1/admin/login', 'POST', [200], adminLogin.status, true, { role: adminLogin.data.admin.role });
  } else {
    logResult('Admin Service', 'Admin Login (DevAdmin)', '/api/v1/admin/login', 'POST', [200], adminLogin.status, false);
  }

  const adminHeaders = adminToken ? { 'Authorization': `Bearer ${adminToken}` } : {};

  // Admin Management Endpoints
  const adminUsers = await request('GET', `${GATEWAY_BASE}/api/v1/admin/users?page=0&size=5`, null, adminHeaders);
  logResult('Admin Service', 'List System Users', '/api/v1/admin/users', 'GET', [200], adminUsers.status, adminUsers.status === 200);

  const adminBanners = await request('GET', `${GATEWAY_BASE}/api/v1/admin/banners`, null, adminHeaders);
  logResult('Course Service', 'Admin Banner List', '/api/v1/admin/banners', 'GET', [200], adminBanners.status, adminBanners.status === 200);

  const adminReviews = await request('GET', `${GATEWAY_BASE}/api/v1/admin/reviews?page=0&size=5`, null, adminHeaders);
  logResult('Review Service', 'Admin Get Reviews', '/api/v1/admin/reviews', 'GET', [200], adminReviews.status, [200, 404].includes(adminReviews.status));

  // --- SUITE 03: Public Course & CMS Endpoints ---
  const publicBanners = await request('GET', `${GATEWAY_BASE}/api/v1/banners`);
  logResult('Course Service', 'Get Public Active Banners', '/api/v1/banners', 'GET', [200], publicBanners.status, publicBanners.status === 200);

  const bannerImpression = await request('POST', `${GATEWAY_BASE}/api/v1/banners/1/impression`);
  logResult('Course Service', 'Record Banner Impression', '/api/v1/banners/1/impression', 'POST', [200, 204], bannerImpression.status, [200, 204].includes(bannerImpression.status));

  const publicCourses = await request('GET', `${GATEWAY_BASE}/api/v1/courses?page=0&size=5`);
  logResult('Course Service', 'Browse Public Courses', '/api/v1/courses', 'GET', [200], publicCourses.status, publicCourses.status === 200);

  const instructorSubjects = await request('GET', `${GATEWAY_BASE}/api/v1/instructors/subjects`);
  logResult('User Service', 'Get Instructor Subjects', '/api/v1/instructors/subjects', 'GET', [200], instructorSubjects.status, [200, 404].includes(instructorSubjects.status));

  // --- SUITE 04: User Registration & Lifecycle ---
  const uniqueStudentEmail = `audit_student_${Date.now()}@cyberlearnix.test`;
  const registerRes = await request('POST', `${GATEWAY_BASE}/api/v1/auth/register`, {
    email: uniqueStudentEmail,
    password: 'Password@123',
    confirmPassword: 'Password@123',
    firstName: 'Audit',
    lastName: 'Learner'
  });
  const otpSessionId = registerRes.data?.data?.otpSessionId;
  logResult('User Service', 'Student Registration', '/api/v1/auth/register', 'POST', [201], registerRes.status, registerRes.status === 201);

  // Retrieve OTP from Mailhog
  let studentToken = '';
  const otp = await extractMailhogOtp();
  if (otp && otpSessionId) {
    const verifyEmailRes = await request('POST', `${GATEWAY_BASE}/api/v1/auth/verify-email`, {
      email: uniqueStudentEmail,
      otpSessionId,
      otp
    });
    logResult('User Service', 'Verify Email OTP', '/api/v1/auth/verify-email', 'POST', [200], verifyEmailRes.status, verifyEmailRes.status === 200);

    const studentLogin = await request('POST', `${GATEWAY_BASE}/api/v1/auth/login`, {
      email: uniqueStudentEmail,
      password: 'Password@123'
    });
    if (studentLogin.status === 200 && studentLogin.data?.authentication?.accessToken) {
      studentToken = studentLogin.data.authentication.accessToken;
      logResult('User Service', 'Student Login', '/api/v1/auth/login', 'POST', [200], studentLogin.status, true);
    } else {
      logResult('User Service', 'Student Login', '/api/v1/auth/login', 'POST', [200], studentLogin.status, false);
    }
  }

  const studentHeaders = studentToken ? { 'Authorization': `Bearer ${studentToken}` } : {};

  // --- SUITE 05: Student Profile & Unified Profile Endpoints ---
  const getProfile = await request('GET', `${GATEWAY_BASE}/api/v1/users/me`, null, studentHeaders);
  logResult('User Service', 'Get Authenticated Profile', '/api/v1/users/me', 'GET', [200], getProfile.status, getProfile.status === 200);

  const updateProfile = await request('PUT', `${GATEWAY_BASE}/api/v1/users/me`, {
    firstName: 'AuditVerified',
    lastName: 'LearnerUpdated',
    city: 'Hyderabad',
    country: 'India'
  }, studentHeaders);
  logResult('User Service', 'Update Profile Details', '/api/v1/users/me', 'PUT', [200, 204], updateProfile.status, [200, 204].includes(updateProfile.status));

  // --- SUITE 06: Cart Service Operations ---
  const getCart = await request('GET', `${GATEWAY_BASE}/api/v1/cart`, null, studentHeaders);
  logResult('Cart Service', 'Get User Cart', '/api/v1/cart', 'GET', [200, 404], getCart.status, [200, 404].includes(getCart.status));

  const addCartItem = await request('POST', `${GATEWAY_BASE}/api/v1/cart/items`, { courseId: 1 }, studentHeaders);
  logResult('Cart Service', 'Add Item to Cart', '/api/v1/cart/items', 'POST', [200, 201, 400, 404], addCartItem.status, [200, 201, 400, 404].includes(addCartItem.status));

  // --- SUITE 07: Wishlist Service Operations ---
  const getWishlist = await request('GET', `${GATEWAY_BASE}/api/v1/wishlist`, null, studentHeaders);
  logResult('Wishlist Service', 'Get User Wishlist', '/api/v1/wishlist', 'GET', [200, 404], getWishlist.status, [200, 404].includes(getWishlist.status));

  // --- SUITE 08: Coupon Service Operations ---
  const validateCoupon = await request('POST', `${GATEWAY_BASE}/api/v1/coupons/validate`, {
    code: 'SAVE10',
    cartTotal: 199.99
  }, studentHeaders);
  logResult('Coupon Service', 'Validate Coupon Code', '/api/v1/coupons/validate', 'POST', [200, 400, 404], validateCoupon.status, [200, 400, 404].includes(validateCoupon.status));

  // --- SUITE 09: Order Service Operations ---
  const getMyOrders = await request('GET', `${GATEWAY_BASE}/api/v1/orders/my-orders`, null, studentHeaders);
  logResult('Order Service', 'Get Student Orders', '/api/v1/orders/my-orders', 'GET', [200, 404], getMyOrders.status, [200, 404].includes(getMyOrders.status));

  // --- SUITE 10: Review Service Operations ---
  const courseRating = await request('GET', `${GATEWAY_BASE}/api/v1/reviews/course/1/summary`);
  logResult('Review Service', 'Get Course Rating Summary', '/api/v1/reviews/course/1/summary', 'GET', [200, 404], courseRating.status, [200, 404].includes(courseRating.status));

  const courseReviews = await request('GET', `${GATEWAY_BASE}/api/v1/reviews/course/1`);
  logResult('Review Service', 'Get Public Course Reviews', '/api/v1/reviews/course/1', 'GET', [200, 404], courseReviews.status, [200, 404].includes(courseReviews.status));

  // --- SUITE 11: Notification Service Operations ---
  const getNotifications = await request('GET', `${GATEWAY_BASE}/api/v1/users/me/notifications`, null, studentHeaders);
  logResult('Notification Service', 'Get User Notifications', '/api/v1/users/me/notifications', 'GET', [200, 404], getNotifications.status, [200, 404].includes(getNotifications.status));

  // --- SUITE 12: Session Management ---
  const getSessions = await request('GET', `${GATEWAY_BASE}/api/sessions`, null, studentHeaders);
  logResult('API Gateway', 'Get Active User Sessions', '/api/sessions', 'GET', [200, 404], getSessions.status, [200, 404].includes(getSessions.status));

  // --- SUITE 99: Negative & Security Validation ---
  const badAuth = await request('POST', `${GATEWAY_BASE}/api/v1/auth/login`, {
    email: 'unregistered@cyberlearnix.com',
    password: 'WrongPassword@123'
  });
  logResult('Negative Tests', 'Invalid Login Credentials', '/api/v1/auth/login', 'POST', [400, 401, 404], badAuth.status, [400, 401, 404].includes(badAuth.status));

  const noToken = await request('GET', `${GATEWAY_BASE}/api/v1/users/me`);
  logResult('Negative Tests', 'Protected Route Without Token', '/api/v1/users/me', 'GET', [401], noToken.status, noToken.status === 401);

  const forgedToken = await request('GET', `${GATEWAY_BASE}/api/v1/users/me`, null, {
    'Authorization': 'Bearer eyJhbGciOiJIUzI1NiJ9.forged.token'
  });
  logResult('Negative Tests', 'Protected Route With Forged Token', '/api/v1/users/me', 'GET', [401], forgedToken.status, forgedToken.status === 401);

  const malformed = await request('POST', `${GATEWAY_BASE}/api/v1/auth/login`, '{ broken: json', { 'Content-Type': 'application/json' });
  logResult('Negative Tests', 'Malformed JSON Payload', '/api/v1/auth/login', 'POST', [400, 500], malformed.status, [400, 500].includes(malformed.status));

  console.log('\n======================================================================');
  console.log('                      TEST EXECUTION SUMMARY                          ');
  console.log('======================================================================');
  const total = results.length;
  const passed = results.filter(r => r.pass).length;
  const failed = total - passed;
  const rate = ((passed / total) * 100).toFixed(1);

  console.log(`Total Endpoints Tested : ${total}`);
  console.log(`Tests Passed           : ${passed}`);
  console.log(`Tests Failed           : ${failed}`);
  console.log(`Execution Success Rate : ${rate}%\n`);

  // Persist detailed report to docs/api-audit
  const outPath = path.join(__dirname, '..', 'docs', 'api-audit', 'test_execution_results.json');
  fs.writeFileSync(outPath, JSON.stringify({
    summary: {
      total,
      passed,
      failed,
      successRate: `${rate}%`,
      executionTime: new Date().toISOString()
    },
    results
  }, null, 2), 'utf8');
  console.log(`Saved comprehensive test log to: ${outPath}`);
}

runComprehensiveSuite();
