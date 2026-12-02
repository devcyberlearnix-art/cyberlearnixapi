const GATEWAY_URL = 'http://localhost:8079';

async function fetchJson(path, options = {}) {
  const url = `${GATEWAY_URL}${path}`;
  const res = await fetch(url, options);
  let body = null;
  const text = await res.text();
  try {
    body = text ? JSON.parse(text) : null;
  } catch (e) {
    body = text;
  }
  return { status: res.status, ok: res.ok, body, text };
}

async function runTests() {
  console.log('========================================================================');
  console.log('   ASIVO LMS — EXHAUSTIVE MICROSERVICES API AUDIT & TEST MATRIX');
  console.log('========================================================================\n');

  // STEP 0: Authenticate Roles
  const adminRes = await fetchJson('/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' })
  });
  const adminToken = adminRes.body?.authentication?.accessToken;

  const studentRes = await fetchJson('/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'student01@cyberlearnix.test', password: 'Password@123' })
  });
  const studentToken = studentRes.body?.authentication?.accessToken;

  const instructorRes = await fetchJson('/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'instructor01@cyberlearnix.test', password: 'Password13!' })
  });
  const instructorToken = instructorRes.body?.authentication?.accessToken;

  console.log(`[AUTH] Admin: ${Boolean(adminToken)}, Student: ${Boolean(studentToken)}, Instructor: ${Boolean(instructorToken)}\n`);

  const results = [];

  function record(service, method, endpoint, testCase, expectedStatus, actualStatus, summary) {
    const passed = (expectedStatus === actualStatus) || (Array.isArray(expectedStatus) && expectedStatus.includes(actualStatus));
    results.push({ service, method, endpoint, testCase, expectedStatus, actualStatus, passed, summary });
    const mark = passed ? '✅ PASS' : '❌ FAIL';
    console.log(`${mark} [${service}] ${method} ${endpoint} | Case: ${testCase} | Expected: ${expectedStatus} | Actual: ${actualStatus}`);
  }

  // --- SERVICE 1: ORDER SERVICE (Port 8084 via Gateway) ---
  console.log('--- 1. ORDER SERVICE TESTS ---');
  // 1.1 GET /api/v1/orders/admin (Missing auth)
  let r = await fetchJson('/api/v1/orders/admin');
  record('Order', 'GET', '/api/v1/orders/admin', 'Missing Auth', [401, 403], r.status, 'Rejected without JWT');

  // 1.2 GET /api/v1/orders/admin (Wrong role: Student)
  r = await fetchJson('/api/v1/orders/admin', { headers: { Authorization: `Bearer ${studentToken}` } });
  record('Order', 'GET', '/api/v1/orders/admin', 'Wrong Role (Student)', [401, 403], r.status, 'Students blocked from Admin Orders');

  // 1.3 GET /api/v1/orders/admin (Valid Admin)
  r = await fetchJson('/api/v1/orders/admin', { headers: { Authorization: `Bearer ${adminToken}` } });
  record('Order', 'GET', '/api/v1/orders/admin', 'Valid Admin Auth', 200, r.status, `Returned ${r.body?.data?.length || 0} orders`);

  // 1.4 GET /api/v1/orders/analytics (Valid Admin)
  r = await fetchJson('/api/v1/orders/analytics', { headers: { Authorization: `Bearer ${adminToken}` } });
  record('Order', 'GET', '/api/v1/orders/analytics', 'Valid Admin Auth', 200, r.status, `Analytics: total=${r.body?.data?.totalOrders}`);

  // 1.5 GET /api/v1/orders/my-orders (Student Auth)
  r = await fetchJson('/api/v1/orders/my-orders', { headers: { Authorization: `Bearer ${studentToken}` } });
  record('Order', 'GET', '/api/v1/orders/my-orders', 'Valid Student Auth', 200, r.status, `Student orders: ${r.body?.data?.length || 0}`);

  // 1.6 POST /api/v1/orders/create (Invalid Request: empty body)
  r = await fetchJson('/api/v1/orders/create', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${studentToken}` },
    body: JSON.stringify({})
  });
  record('Order', 'POST', '/api/v1/orders/create', 'Invalid Body (No courses/cart)', [400, 422], r.status, 'Rejected empty order request');

  // 1.7 GET /api/v1/orders/{orderId} (Not Found)
  r = await fetchJson('/api/v1/orders/00000000-0000-0000-0000-000000000000', {
    headers: { Authorization: `Bearer ${adminToken}` }
  });
  record('Order', 'GET', '/api/v1/orders/{orderId}', 'Not Found OrderId', [404, 400], r.status, '404 on nonexistent order');

  // --- SERVICE 2: COUPON SERVICE (Port 8082 via Gateway) ---
  console.log('\n--- 2. COUPON SERVICE TESTS ---');
  // 2.1 GET /api/v1/coupons (Public)
  r = await fetchJson('/api/v1/coupons');
  record('Coupon', 'GET', '/api/v1/coupons', 'Public Catalog', 200, r.status, `Returned ${r.body?.data?.length || 0} coupons`);

  // 2.2 GET /api/v1/coupons/validate/{code} (Quick validation)
  r = await fetchJson('/api/v1/coupons/validate/TESTCODE999');
  record('Coupon', 'GET', '/api/v1/coupons/validate/{code}', 'Nonexistent Code', [404, 200], r.status, `Response: ${r.text}`);

  // 2.3 POST /api/v1/coupons/validate (Valid Student check)
  r = await fetchJson('/api/v1/coupons/validate', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${studentToken}` },
    body: JSON.stringify({ couponCode: 'SPRING2026', courseId: 1000, price: 99.99 })
  });
  record('Coupon', 'POST', '/api/v1/coupons/validate', 'Validate Request', 200, r.status, `Validation valid: ${r.body?.data?.valid}`);

  // 2.4 POST /api/v1/coupons (Wrong role: Student unauthorized to create coupons)
  r = await fetchJson('/api/v1/coupons', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${studentToken}` },
    body: JSON.stringify({ code: 'HACK2026', title: 'Invalid', discountType: 'PERCENTAGE', discountValue: 50 })
  });
  record('Coupon', 'POST', '/api/v1/coupons', 'Wrong Role (Student Create)', [401, 403], r.status, 'Student blocked from creating coupon');

  // --- SERVICE 3: REVIEW SERVICE (Port 8089 via Gateway) ---
  console.log('\n--- 3. REVIEW SERVICE TESTS ---');
  // 3.1 GET /api/v1/reviews/course/1000/summary (Public)
  r = await fetchJson('/api/v1/reviews/course/1000/summary');
  record('Review', 'GET', '/api/v1/reviews/course/{id}/summary', 'Public Summary', 200, r.status, `Avg: ${r.body?.averageRating}, Total: ${r.body?.totalReviews}`);

  // 3.2 GET /api/v1/reviews/course/1000 (Public List)
  r = await fetchJson('/api/v1/reviews/course/1000');
  record('Review', 'GET', '/api/v1/reviews/course/{id}', 'Public Reviews', 200, r.status, `Count: ${r.body?.content?.length || 0}`);

  // 3.3 GET /api/v1/admin/reviews (Missing Auth)
  r = await fetchJson('/api/v1/admin/reviews');
  record('Review', 'GET', '/api/v1/admin/reviews', 'Missing Auth', [401, 403], r.status, 'Blocked unauthenticated admin call');

  // 3.4 GET /api/v1/admin/reviews (Valid Admin)
  r = await fetchJson('/api/v1/admin/reviews', { headers: { Authorization: `Bearer ${adminToken}` } });
  record('Review', 'GET', '/api/v1/admin/reviews', 'Valid Admin', 200, r.status, `Total Elements: ${r.body?.totalElements}`);

  // 3.5 POST /api/v1/reviews (Invalid Rating > 5)
  r = await fetchJson('/api/v1/reviews', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${studentToken}` },
    body: JSON.stringify({ courseId: 1000, rating: 10, comment: 'Invalid rating' })
  });
  record('Review', 'POST', '/api/v1/reviews', 'Invalid Rating (>5)', [400, 422], r.status, 'Validation constraint caught rating > 5');

  // --- SERVICE 4: INSTRUCTOR SERVICE (Port 8088 via Gateway) ---
  console.log('\n--- 4. INSTRUCTOR SERVICE TESTS ---');
  const instructorId = '9994b27a-eb9e-52d6-a7d6-2af418cb9ccc';
  // 4.1 GET /api/v1/instructors/{id}/courses (Valid Instructor)
  r = await fetchJson(`/api/v1/instructors/${instructorId}/courses`, {
    headers: { Authorization: `Bearer ${instructorToken}` }
  });
  record('Instructor', 'GET', '/api/v1/instructors/{id}/courses', 'Valid Instructor', 200, r.status, `Courses count: ${r.body?.data?.length || 0}`);

  // 4.2 GET /api/v1/instructors/{id}/dashboard (Valid Instructor)
  r = await fetchJson(`/api/v1/instructors/${instructorId}/dashboard`, {
    headers: { Authorization: `Bearer ${instructorToken}` }
  });
  record('Instructor', 'GET', '/api/v1/instructors/{id}/dashboard', 'Valid Instructor Dashboard', 200, r.status, `Dashboard returned for instructor`);

  // 4.3 GET /api/v1/instructors/{id}/dashboard (Missing Auth)
  r = await fetchJson(`/api/v1/instructors/${instructorId}/dashboard`);
  record('Instructor', 'GET', '/api/v1/instructors/{id}/dashboard', 'Missing Auth', [401, 403], r.status, 'Blocked unauthenticated dashboard query');

  // --- SERVICE 5: NOTIFICATION SERVICE (Port 8093 via Gateway) ---
  console.log('\n--- 5. NOTIFICATION SERVICE TESTS ---');
  // 5.1 GET /api/v1/users/me/notifications (Student Auth)
  r = await fetchJson('/api/v1/users/me/notifications', {
    headers: { Authorization: `Bearer ${studentToken}` }
  });
  record('Notification', 'GET', '/api/v1/users/me/notifications', 'Valid Student Auth', 200, r.status, `Notifications: ${r.body?.data?.length || 0}`);

  // 5.2 GET /api/v1/users/me/count (Student Auth)
  r = await fetchJson('/api/v1/users/me/count', {
    headers: { Authorization: `Bearer ${studentToken}` }
  });
  record('Notification', 'GET', '/api/v1/users/me/count', 'Valid Student Count', 200, r.status, `Unread count: ${r.body?.data?.unreadCount}`);

  // 5.3 GET /api/v1/preferences (Student Auth)
  r = await fetchJson('/api/v1/preferences', {
    headers: { Authorization: `Bearer ${studentToken}` }
  });
  record('Notification', 'GET', '/api/v1/preferences', 'Valid Student Prefs', 200, r.status, `Preferences returned`);

  // 5.4 PUT /api/v1/preferences (Update toggles)
  r = await fetchJson('/api/v1/preferences', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${studentToken}` },
    body: JSON.stringify({ emailEnabled: true, pushEnabled: true, inAppEnabled: true })
  });
  record('Notification', 'PUT', '/api/v1/preferences', 'Update Prefs', 200, r.status, `Updated preferences`);

  // 5.5 GET /api/v1/admin/system-health (Missing Auth)
  r = await fetchJson('/api/v1/admin/system-health');
  record('Notification', 'GET', '/api/v1/admin/system-health', 'Missing Auth', [401, 403], r.status, 'Blocked unauthenticated system health');

  console.log('\n========================================================================');
  const passCount = results.filter(x => x.passed).length;
  console.log(`TOTAL API TESTS: ${results.length} | PASSED: ${passCount} | FAILED: ${results.length - passCount}`);
  console.log('========================================================================');
}

runTests().catch(e => {
  console.error('Fatal test runner error:', e);
  process.exit(1);
});

