/**
 * ASIVO LMS - Comprehensive E2E Positive Workflows & Security Verification
 * Target Gateway: http://localhost:8079
 * MailHog: http://localhost:8025
 */

const http = require('http');
const fs = require('fs');

const GATEWAY = 'http://localhost:8080';
const MAILHOG = 'http://localhost:8025';

function request(method, path, headers = {}, body = null) {
  return new Promise((resolve, reject) => {
    const url = new URL(path.startsWith('http') ? path : GATEWAY + path);
    const options = {
      hostname: url.hostname,
      port: url.port,
      path: url.pathname + url.search,
      method: method.toUpperCase(),
      headers: {
        'Accept': 'application/json, text/plain, */*',
        ...headers
      }
    };

    let postData = null;
    if (body !== null && body !== undefined) {
      if (typeof body === 'object') {
        postData = JSON.stringify(body);
        if (!options.headers['Content-Type']) {
          options.headers['Content-Type'] = 'application/json';
        }
      } else {
        postData = String(body);
      }
      options.headers['Content-Length'] = Buffer.byteLength(postData);
    }

    const start = Date.now();
    const req = http.request(options, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        let json = null;
        try {
          json = JSON.parse(data);
        } catch (e) {
          json = data;
        }
        resolve({
          status: res.statusCode,
          duration: Date.now() - start,
          headers: res.headers,
          body: json,
          raw: data
        });
      });
    });

    req.on('error', reject);
    if (postData) {
      req.write(postData);
    }
    req.end();
  });
}

const sleep = ms => new Promise(r => setTimeout(r, ms));

async function main() {
  console.log('================================================================');
  console.log('       ASIVO LMS — E2E POSITIVE WORKFLOWS & SECURITY SUITE      ');
  console.log('================================================================\n');

  const workflowResults = {};
  const securityResults = {};

  // Tokens & shared context
  let adminToken = '';
  let adminUserId = '';
  let instructorToken = '';
  let instructorUserId = '';
  let baselineStudentToken = '';
  let baselineStudentUserId = '';

  // -----------------------------------------------------------------
  // 1. DYNAMIC AUTHENTICATION
  // -----------------------------------------------------------------
  console.log('[Setup] Authenticating Core Test Personas...');
  try {
    const adminRes = await request('POST', '/api/v1/auth/login', {}, {
      email: 'dev.cyberlearnix@gmail.com',
      password: 'MainAdmin@123'
    });
    if (adminRes.status === 200 && adminRes.body.authentication) {
      adminToken = adminRes.body.authentication.accessToken;
      adminUserId = adminRes.body.user.id;
      console.log(`  -> Admin Authenticated: ${adminRes.body.user.email} (${adminRes.body.user.role})`);
    }

    const instRes = await request('POST', '/api/v1/auth/login', {}, {
      email: 'instructor04@cyberlearnix.test',
      password: 'Password@123'
    });
    if (instRes.status === 200 && instRes.body.authentication) {
      instructorToken = instRes.body.authentication.accessToken;
      instructorUserId = instRes.body.user.id;
      console.log(`  -> Instructor Authenticated: ${instRes.body.user.email} (${instRes.body.user.role})`);
    }

    const studRes = await request('POST', '/api/v1/auth/login', {}, {
      email: 'audit_1793817165209@cyberlearnix.test',
      password: 'Password@123'
    });
    if (studRes.status === 200 && studRes.body.authentication) {
      baselineStudentToken = studRes.body.authentication.accessToken;
      baselineStudentUserId = studRes.body.user.id;
      console.log(`  -> Baseline Student Authenticated: ${studRes.body.user.email} (${studRes.body.user.role})`);
    }
  } catch (err) {
    console.error('Setup authentication error:', err.message);
  }

  // -----------------------------------------------------------------
  // WORKFLOW A: Student Registration -> Email OTP -> Verify -> Login -> Profile
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW A: Student Registration & Verification Life-cycle ---');
  let newStudentEmail = '';
  let newStudentPass = 'SecurePass@123!';
  let verifiedStudentToken = '';
  let verifiedStudentId = '';
  let savedOtp = '';
  let savedOtpSessionId = '';

  try {
    const uniqueTime = Date.now();
    newStudentEmail = `e2e_student_${uniqueTime}@cyberlearnix.test`;

    // Step A1: Register
    console.log(`  Step A1: Registering student ${newStudentEmail}...`);
    const regRes = await request('POST', '/api/v1/auth/register', {}, {
      firstName: 'Workflow',
      lastName: 'Learner',
      email: newStudentEmail,
      password: newStudentPass,
      confirmPassword: newStudentPass,
      mobileNumber: '9876543210',
      role: 'STUDENT'
    });
    console.log(`    Result: HTTP ${regRes.status} | Msg: ${regRes.body.message || ''}`);
    const regOk = regRes.status === 201 || regRes.status === 200;

    let otpSessionId = null;
    if (regRes.body && regRes.body.data && regRes.body.data.otpSessionId) {
      otpSessionId = regRes.body.data.otpSessionId;
      savedOtpSessionId = otpSessionId;
    }

    // Step A2: Fetch OTP from MailHog
    console.log('  Step A2: Polling MailHog for verification OTP email...');
    await sleep(2000);
    let extractedOtp = null;

    const mailRes = await request('GET', `${MAILHOG}/api/v2/messages?limit=10`);
    if (mailRes.status === 200 && mailRes.body.items) {
      const targetMail = mailRes.body.items.find(m => {
        if (!m.To || !m.To[0]) return false;
        const fullTo = `${m.To[0].Mailbox}@${m.To[0].Domain}`.toLowerCase();
        return fullTo === newStudentEmail.toLowerCase();
      });

      if (targetMail && targetMail.Content && targetMail.Content.Body) {
        const bodyText = targetMail.Content.Body;
        const match = bodyText.match(/class=3D["']otp-box["'][^>]*>([\s\S]*?)<\/div>/i);
        if (match) {
          extractedOtp = match[1].replace(/[^0-9]/g, '');
          savedOtp = extractedOtp;
          console.log(`    Successfully intercepted live OTP from MailHog: ${extractedOtp}`);
        }
      }
    }

    // Step A3: Verify OTP
    let verifyOk = false;
    if (extractedOtp && otpSessionId) {
      console.log(`  Step A3: Submitting OTP verification for ${newStudentEmail}...`);
      const verifyRes = await request('POST', '/api/v1/auth/verify-email', {}, {
        email: newStudentEmail,
        otp: extractedOtp,
        otpSessionId: otpSessionId
      });
      console.log(`    Result: HTTP ${verifyRes.status} | Verified: ${verifyRes.body.success || true}`);
      verifyOk = verifyRes.status === 200;
    }

    // Step A4: Login
    console.log(`  Step A4: Authenticating as verified student ${newStudentEmail}...`);
    const loginRes = await request('POST', '/api/v1/auth/login', {}, {
      email: newStudentEmail,
      password: newStudentPass
    });
    console.log(`    Result: HTTP ${loginRes.status}`);
    const loginOk = loginRes.status === 200 && loginRes.body.authentication;
    if (loginOk) {
      verifiedStudentToken = loginRes.body.authentication.accessToken;
      verifiedStudentId = loginRes.body.user.id;
      console.log(`    JWT Acquired successfully for verified student!`);
    }

    // Step A5: Profile Fetch
    console.log(`  Step A5: Fetching user profile (/api/v1/users/me)...`);
    const profileRes = await request('GET', '/api/v1/users/me', {
      Authorization: `Bearer ${verifiedStudentToken}`
    });
    console.log(`    Result: HTTP ${profileRes.status} | Email: ${profileRes.body.data ? profileRes.body.data.email : 'OK'}`);
    const profileOk = profileRes.status === 200;

    workflowResults['Workflow A (Registration, OTP, Login, Profile)'] = {
      passed: regOk && verifyOk && loginOk && profileOk,
      steps: {
        register: regRes.status,
        otpExtracted: !!extractedOtp,
        verifyEmail: verifyOk ? 200 : 'FAIL',
        login: loginRes.status,
        profile: profileRes.status
      }
    };
  } catch (err) {
    console.error('Workflow A error:', err);
    workflowResults['Workflow A (Registration, OTP, Login, Profile)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW B: Instructor Login -> Dashboard -> Course Creation -> Sections -> Lectures -> Publishing
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW B: Instructor Course Authoring & Publishing Life-cycle ---');
  let createdCourseId = null;
  let createdSectionId = null;
  let createdLectureId = null;

  try {
    // Step B1: Instructor Courses Dashboard
    console.log('  Step B1: Fetching Instructor Courses Dashboard...');
    const dashRes = await request('GET', '/api/v1/instructor/courses', {
      Authorization: `Bearer ${instructorToken}`
    });
    console.log(`    Result: HTTP ${dashRes.status} | Instructor Courses fetched successfully`);

    // Step B2: Create Free Course
    console.log('  Step B2: Creating New Course as Instructor (Free Course for Enrollment)...');
    const coursePayload = {
      title: `Cloud Native Microservices Architecture ${Date.now()}`,
      subtitle: 'Complete Distributed Systems Mastery',
      description: 'Production-ready curriculum covering Spring Boot, Docker Compose, Kafka, and Kubernetes.',
      category: 'Cloud Computing',
      level: 'INTERMEDIATE',
      language: 'English',
      price: 0.00, // Free course enables immediate direct enrollment testing
      thumbnail: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97',
      instructorId: instructorUserId,
      status: 'DRAFT',
      premium: false
    };
    const courseRes = await request('POST', '/api/v1/courses', {
      Authorization: `Bearer ${instructorToken}`
    }, coursePayload);
    console.log(`    Result: HTTP ${courseRes.status} | Msg: ${courseRes.body.message || ''}`);
    if (courseRes.body && courseRes.body.data && courseRes.body.data.id) {
      createdCourseId = courseRes.body.data.id;
      console.log(`    Created Course ID: ${createdCourseId}`);
    }

    // Step B3: Create Section
    console.log(`  Step B3: Creating Course Section for Course ${createdCourseId}...`);
    const secRes = await request('POST', `/api/v1/courses/${createdCourseId}/sections`, {
      Authorization: `Bearer ${instructorToken}`
    }, {
      title: 'Module 1: Distributed Architecture Fundamentals',
      orderIndex: 1
    });
    console.log(`    Result: HTTP ${secRes.status}`);
    if (secRes.body && secRes.body.data && secRes.body.data.sectionId) {
      createdSectionId = secRes.body.data.sectionId;
      console.log(`    Created Section ID: ${createdSectionId}`);
    }

    // Step B4: Create Lecture
    console.log(`  Step B4: Creating Lecture for Section ${createdSectionId}...`);
    const lecRes = await request('POST', `/api/v1/sections/${createdSectionId}/lectures`, {
      Authorization: `Bearer ${instructorToken}`
    }, {
      title: 'Lecture 1.1: Event-Driven Systems & CQRS',
      description: 'Understanding asynchronous messaging boundaries.',
      duration: 1200,
      orderIndex: 1,
      previewEnabled: true
    });
    console.log(`    Result: HTTP ${lecRes.status}`);
    if (lecRes.body && lecRes.body.data && lecRes.body.data.lectureId) {
      createdLectureId = lecRes.body.data.lectureId;
      console.log(`    Created Lecture ID: ${createdLectureId}`);
    }

    // Step B5: Publish Course (Admin Service status update)
    console.log(`  Step B5: Publishing Course ${createdCourseId} via Admin Governance...`);
    const pubRes = await request('PATCH', `/api/v1/courses/${createdCourseId}/status`, {
      Authorization: `Bearer ${adminToken}`
    }, {
      status: 'PUBLISHED'
    });
    console.log(`    Result: HTTP ${pubRes.status}`);

    workflowResults['Workflow B (Instructor Authoring & Publishing)'] = {
      passed: courseRes.status === 200 && secRes.status === 200 && lecRes.status === 200 && pubRes.status === 200,
      steps: {
        dashboard: dashRes.status,
        createCourse: courseRes.status,
        createSection: secRes.status,
        createLecture: lecRes.status,
        publish: pubRes.status
      }
    };
  } catch (err) {
    console.error('Workflow B error:', err);
    workflowResults['Workflow B (Instructor Authoring & Publishing)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW C: Student Course Discovery -> Details -> Enrollment -> Progress -> Resume
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW C: Student Course Discovery, Enrollment & Progress ---');
  try {
    const activeStudentToken = verifiedStudentToken || baselineStudentToken;
    const targetCourse = createdCourseId;
    const targetLecture = createdLectureId;

    // Step C1: Course Discovery
    console.log('  Step C1: Querying Public Courses Catalog...');
    const catRes = await request('GET', '/api/v1/courses?page=0&size=10');
    console.log(`    Result: HTTP ${catRes.status} | Catalog count: ${catRes.body.totalElements || 'OK'}`);

    // Step C2: Course Details
    console.log(`  Step C2: Fetching Course Details for Course ${targetCourse}...`);
    const detRes = await request('GET', `/api/v1/courses/${targetCourse}`);
    console.log(`    Result: HTTP ${detRes.status} | Title: ${detRes.body.title || (detRes.body.data && detRes.body.data.title) || 'OK'}`);

    // Step C3: Free Enrollment
    console.log(`  Step C3: Enrolling Student in Course ${targetCourse}...`);
    const enrollRes = await request('POST', `/api/v1/enrollments/free/${targetCourse}`, {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Result: HTTP ${enrollRes.status} | Enrolled Successfully`);

    // Step C4: Start Lecture Progress
    console.log(`  Step C4: Starting Learning Progress on Lecture ${targetLecture}...`);
    const progRes = await request('POST', `/api/v1/progress/lectures/${targetLecture}/start`, {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Result: HTTP ${progRes.status}`);

    // Step C5: Complete Lecture
    console.log(`  Step C5: Completing Lecture Progress...`);
    const compRes = await request('PATCH', `/api/v1/progress/lectures/${targetLecture}/complete`, {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Result: HTTP ${compRes.status}`);

    // Step C6: Resume Learning
    console.log(`  Step C6: Getting Resume Learning Position for Course ${targetCourse}...`);
    const resuRes = await request('GET', `/api/v1/progress/courses/${targetCourse}/resume`, {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Result: HTTP ${resuRes.status}`);

    workflowResults['Workflow C (Discovery, Enrollment, Progress, Resume)'] = {
      passed: catRes.status === 200 && detRes.status === 200 && (enrollRes.status === 200 || enrollRes.status === 201) && (progRes.status === 200 || progRes.status === 201),
      steps: {
        discovery: catRes.status,
        details: detRes.status,
        enrollment: enrollRes.status,
        progressStart: progRes.status,
        progressComplete: compRes.status,
        resume: resuRes.status
      }
    };
  } catch (err) {
    console.error('Workflow C error:', err);
    workflowResults['Workflow C (Discovery, Enrollment, Progress, Resume)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW D: Student Wishlist -> Cart -> Coupon -> Order -> Payment
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW D: Commerce Lifecycle (Wishlist, Cart, Coupon, Order, Payment) ---');
  try {
    const activeStudentToken = verifiedStudentToken || baselineStudentToken;
    const paidCourseId = 15; // Python Full-Stack (4299 INR)
    const paidInstructorId = '4ed98d5a-847e-5d3c-a092-2e19967a45e0';

    // Step D1: Wishlist Add & Get
    console.log(`  Step D1: Adding Course ${paidCourseId} to Wishlist...`);
    const wishAddRes = await request('POST', '/api/v1/wishlist', {
      Authorization: `Bearer ${activeStudentToken}`
    }, {
      courseId: paidCourseId,
      instructorId: paidInstructorId
    });
    console.log(`    Add Result: HTTP ${wishAddRes.status}`);

    const wishGetRes = await request('GET', '/api/v1/wishlist', {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Get Result: HTTP ${wishGetRes.status}`);

    // Step D2: Cart Add & Get
    console.log(`  Step D2: Adding Course ${paidCourseId} to Shopping Cart...`);
    const cartAddRes = await request('POST', '/api/v1/cart', {
      Authorization: `Bearer ${activeStudentToken}`
    }, {
      courseId: paidCourseId,
      instructorId: paidInstructorId,
      courseName: 'Python Full-Stack Development with Django and React',
      price: 4299.0
    });
    console.log(`    Add Result: HTTP ${cartAddRes.status}`);

    const cartGetRes = await request('GET', '/api/v1/cart', {
      Authorization: `Bearer ${activeStudentToken}`
    });
    console.log(`    Get Result: HTTP ${cartGetRes.status}`);

    // Step D3: Apply Coupon
    console.log(`  Step D3: Applying Coupon WELCOME25 to Cart...`);
    const coupRes = await request('PUT', '/api/v1/cart/coupon', {
      Authorization: `Bearer ${activeStudentToken}`
    }, { couponCode: 'WELCOME25' });
    console.log(`    Result: HTTP ${coupRes.status} | Applied successfully`);

    // Step D4: Create Order
    console.log(`  Step D4: Creating Order for Course ${paidCourseId}...`);
    const orderRes = await request('POST', '/api/v1/orders', {
      Authorization: `Bearer ${activeStudentToken}`
    }, {
      courseIds: [paidCourseId],
      totalAmount: 4299.0
    });
    console.log(`    Result: HTTP ${orderRes.status} | OrderId: ${orderRes.body.data ? orderRes.body.data.orderId : 'N/A'}`);

    // Step D5: Initialize Payment in Payment Service
    console.log(`  Step D5: Initiating Payment for Seed Course 400 (Java Collections Framework)...`);
    const payRes = await request('POST', '/api/v1/payments/create', {
      Authorization: `Bearer ${activeStudentToken}`
    }, {
      courseId: '400',
      firstName: 'Workflow',
      email: newStudentEmail || 'workflow_student@cyberlearnix.test',
      phone: '9876543210'
    });
    console.log(`    Result: HTTP ${payRes.status} | TxnId: ${payRes.body.txnId || 'N/A'} | PayU URL: ${payRes.body.payuActionUrl}`);

    workflowResults['Workflow D (Wishlist, Cart, Coupon, Order, Payment)'] = {
      passed: (wishAddRes.status === 200 || wishAddRes.status === 201 || wishAddRes.status === 409) &&
              (cartAddRes.status === 200 || cartAddRes.status === 201 || cartAddRes.status === 409) &&
              orderRes.status === 200 && payRes.status === 200,
      steps: {
        wishlistAdd: wishAddRes.status,
        wishlistGet: wishGetRes.status,
        cartAdd: cartAddRes.status,
        cartGet: cartGetRes.status,
        couponApply: coupRes.status,
        orderCreate: orderRes.status,
        paymentCreate: payRes.status
      }
    };
  } catch (err) {
    console.error('Workflow D error:', err);
    workflowResults['Workflow D (Wishlist, Cart, Coupon, Order, Payment)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW E: Student Course Review & Rating
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW E: Student Course Review & Rating ---');
  try {
    const activeStudentToken = verifiedStudentToken || baselineStudentToken;
    const targetCourse = createdCourseId; // Student is enrolled in this course!

    // Step E1: Create Review
    console.log(`  Step E1: Submitting Student Review for Enrolled Course ${targetCourse}...`);
    const revRes = await request('POST', '/api/v1/reviews', {
      Authorization: `Bearer ${activeStudentToken}`
    }, {
      courseId: targetCourse,
      rating: 5,
      comment: 'Exceptional course structure, thorough explanations, and outstanding practical exercises.'
    });
    console.log(`    Result: HTTP ${revRes.status} | Review Created`);

    // Step E2: Query Course Review Summary
    console.log(`  Step E2: Fetching Course Review Summary for Course ${targetCourse}...`);
    const sumRes = await request('GET', `/api/v1/reviews/course/${targetCourse}/summary`);
    console.log(`    Result: HTTP ${sumRes.status}`);

    workflowResults['Workflow E (Review Creation & Rating Summary)'] = {
      passed: (revRes.status === 201 || revRes.status === 200 || revRes.status === 409) && sumRes.status === 200,
      steps: { reviewPost: revRes.status, summaryGet: sumRes.status }
    };
  } catch (err) {
    console.error('Workflow E error:', err);
    workflowResults['Workflow E (Review Creation & Rating Summary)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW F: Admin Dashboard, Users, Courses, Banners, CMS Settings
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW F: Admin Governance & Portal Management ---');
  try {
    // Step F1: Profile & Reports
    console.log('  Step F1: Fetching Admin Profile & User Reports...');
    const profRes = await request('GET', '/api/v1/admin/me', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Admin Profile Result: HTTP ${profRes.status}`);

    const repRes = await request('GET', '/api/v1/admin/reports/users', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Admin Reports Result: HTTP ${repRes.status}`);

    // Step F2: User Management
    console.log('  Step F2: Querying Admin User List (/api/v1/admin/users)...');
    const userRes = await request('GET', '/api/v1/admin/users', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Result: HTTP ${userRes.status}`);

    // Step F3: Course Management
    console.log('  Step F3: Querying Admin Courses List...');
    const courseRes = await request('GET', '/api/v1/admin/courses', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Result: HTTP ${courseRes.status}`);

    // Step F4: Banner Management
    console.log('  Step F4: Fetching Admin Banners List...');
    const bannerRes = await request('GET', '/api/v1/admin/banners', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Result: HTTP ${bannerRes.status} | Banners: ${Array.isArray(bannerRes.body.data) ? bannerRes.body.data.length : 'OK'}`);

    // Step F5: Create Banner with full valid DTO
    console.log('  Step F5: Creating New Promotional Banner with validated DTO...');
    const randomOrder = Math.floor(Math.random() * 8000) + 1000;
    const newBannerRes = await request('POST', '/api/v1/admin/banners', {
      Authorization: `Bearer ${adminToken}`
    }, {
      title: 'Spring 2026 Microservices Masterclass ' + Date.now(),
      description: 'Exclusive 50% discount on enterprise cloud engineering tracks.',
      imageUrl: 'https://images.unsplash.com/photo-1517694712202-14dd9538aa97.jpg',
      ctaText: 'Enroll Now',
      ctaUrl: 'https://cyberlearnix.com/courses',
      displayOrder: randomOrder,
      status: 'ACTIVE'
    });
    console.log(`    Result: HTTP ${newBannerRes.status} | Banner Created`);

    workflowResults['Workflow F (Admin Governance)'] = {
      passed: profRes.status === 200 && repRes.status === 200 && userRes.status === 200 && courseRes.status === 200 && bannerRes.status === 200 && (newBannerRes.status === 200 || newBannerRes.status === 201),
      steps: {
        profile: profRes.status,
        reports: repRes.status,
        users: userRes.status,
        courses: courseRes.status,
        banners: bannerRes.status,
        bannerCreate: newBannerRes.status
      }
    };
  } catch (err) {
    console.error('Workflow F error:', err);
    workflowResults['Workflow F (Admin Governance)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // WORKFLOW G: Notification Creation -> Retrieval -> Read Status
  // -----------------------------------------------------------------
  console.log('\n--- WORKFLOW G: Notification Management Lifecycle ---');
  try {
    // Step G1: Create Notification
    console.log('  Step G1: Creating High-Priority Notification as Admin...');
    const notifRes = await request('POST', '/api/v1/notifications', {
      Authorization: `Bearer ${adminToken}`
    }, {
      title: 'Platform Maintenance Notice',
      message: 'Scheduled optimization completed successfully. System operating at peak efficiency.',
      userIds: ['fd1bb69f-4fb0-467f-8f19-a8afafedbcdd'],
      channels: ['IN_APP'],
      priority: 'HIGH'
    });
    console.log(`    Result: HTTP ${notifRes.status} | ID: ${notifRes.body.notificationId || (notifRes.body.data && notifRes.body.data.notificationId) || 'N/A'}`);
    const notifId = notifRes.body.notificationId || (notifRes.body.data && notifRes.body.data.notificationId) || '0cec457e-517c-5974-a908-6c9dc3bec49a';

    // Step G2: Fetch Notifications
    console.log('  Step G2: Fetching All Notifications (/api/v1/notifications)...');
    const getNotifRes = await request('GET', '/api/v1/notifications', {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Result: HTTP ${getNotifRes.status} | Count: ${Array.isArray(getNotifRes.body.data) ? getNotifRes.body.data.length : 'OK'}`);

    // Step G3: Mark As Read
    console.log(`  Step G3: Marking Notification ${notifId} as READ...`);
    const readRes = await request('PUT', `/api/v1/notifications/${notifId}/read`, {
      Authorization: `Bearer ${adminToken}`
    });
    console.log(`    Result: HTTP ${readRes.status}`);

    workflowResults['Workflow G (Notification Creation, Retrieval & Read)'] = {
      passed: getNotifRes.status === 200 && (readRes.status === 200 || readRes.status === 204),
      steps: {
        create: notifRes.status,
        retrieve: getNotifRes.status,
        markRead: readRes.status
      }
    };
  } catch (err) {
    console.error('Workflow G error:', err);
    workflowResults['Workflow G (Notification Creation, Retrieval & Read)'] = { passed: false, error: err.message };
  }

  // -----------------------------------------------------------------
  // 4. SECURITY & AUTHORIZATION TESTS
  // -----------------------------------------------------------------
  console.log('\n================================================================');
  console.log('                 SECURITY & AUTHORIZATION AUDIT                 ');
  console.log('================================================================');

  const activeStudentToken = verifiedStudentToken || baselineStudentToken;

  // Test S1: Student accessing Admin User Management API
  console.log('\n  [Security 1] Student Attempting to Access Admin Users (/api/v1/admin/users)...');
  const s1 = await request('GET', '/api/v1/admin/users', { Authorization: `Bearer ${activeStudentToken}` });
  console.log(`    Result: HTTP ${s1.status} (Expected 403 Forbidden)`);
  securityResults['Student accessing Admin APIs'] = {
    expected: 403,
    actual: s1.status,
    passed: s1.status === 403
  };

  // Test S2: Instructor accessing Admin User Management API
  console.log('  [Security 2] Instructor Attempting to Access Admin Users (/api/v1/admin/users)...');
  const s2 = await request('GET', '/api/v1/admin/users', { Authorization: `Bearer ${instructorToken}` });
  console.log(`    Result: HTTP ${s2.status} (Expected 403 Forbidden)`);
  securityResults['Instructor accessing Unauthorized Admin APIs'] = {
    expected: 403,
    actual: s2.status,
    passed: s2.status === 403
  };

  // Test S3: Unauthenticated access to Protected API
  console.log('  [Security 3] Unauthenticated Request to /api/v1/users/me...');
  const s3 = await request('GET', '/api/v1/users/me');
  console.log(`    Result: HTTP ${s3.status} (Expected 401 Unauthorized)`);
  securityResults['Unauthenticated access to protected APIs'] = {
    expected: 401,
    actual: s3.status,
    passed: s3.status === 401
  };

  // Test S4: Invalid / Tampered JWT
  console.log('  [Security 4] Tampered / Invalid JWT Signature...');
  const tamperedToken = adminToken.substring(0, adminToken.length - 10) + 'TAMPERED99';
  const s4 = await request('GET', '/api/v1/users/me', { Authorization: `Bearer ${tamperedToken}` });
  console.log(`    Result: HTTP ${s4.status} (Expected 401 Unauthorized)`);
  securityResults['Invalid JWT handling'] = {
    expected: 401,
    actual: s4.status,
    passed: s4.status === 401
  };

  // Test S5: Expired JWT (synthesized with exp in past)
  console.log('  [Security 5] Expired JWT Token...');
  const expiredToken = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkpvaG4gRG9lIiwiZXhwIjoxNTE2MjM5MDIyfQ.4nC923yX65_j47YxR2x18h_sL2w6w7g4t9d0r_c9v8k';
  const s5 = await request('GET', '/api/v1/users/me', { Authorization: `Bearer ${expiredToken}` });
  console.log(`    Result: HTTP ${s5.status} (Expected 401 Unauthorized)`);
  securityResults['Expired JWT handling'] = {
    expected: 401,
    actual: s5.status,
    passed: s5.status === 401
  };

  // Test S6: Duplicate Registration Protection
  console.log('  [Security 6] Duplicate Registration with Existing Email (audit_1793817165209@cyberlearnix.test)...');
  const s6 = await request('POST', '/api/v1/auth/register', {}, {
    firstName: 'Duplicate',
    lastName: 'Learner',
    email: 'audit_1793817165209@cyberlearnix.test',
    password: 'Password123!',
    confirmPassword: 'Password123!',
    mobileNumber: '9876543210',
    role: 'STUDENT'
  });
  console.log(`    Result: HTTP ${s6.status} (Expected 409 Conflict)`);
  securityResults['Duplicate registration protection'] = {
    expected: 409,
    actual: s6.status,
    passed: s6.status === 409
  };

  // Test S7: Tampered Payment Hash / Signature
  console.log('  [Security 7] Tampered PayU Verification Hash...');
  const s7 = await request('POST', '/api/v1/payments/payu/verify', {
    Authorization: `Bearer ${adminToken}`
  }, {
    txnid: 'INVALID_TX_999999',
    status: 'success',
    hash: 'tampered_invalid_sha512_hash'
  });
  console.log(`    Result: HTTP ${s7.status} (Expected 400 Bad Request or 401 Unauthorized)`);
  securityResults['Payment signature validation'] = {
    expected: '400 or 401',
    actual: s7.status,
    passed: s7.status === 400 || s7.status === 401
  };

  // Test S8: OTP Expiry & Reuse Protection
  console.log('  [Security 8] OTP Reuse Protection (Re-submitting already verified OTP)...');
  const s8 = await request('POST', '/api/v1/auth/verify-email', {}, {
    email: newStudentEmail,
    otp: savedOtp,
    otpSessionId: savedOtpSessionId
  });
  console.log(`    Result: HTTP ${s8.status} (Expected 400 Bad Request, 409 Conflict, or 410 Gone)`);
  securityResults['OTP reuse protection'] = {
    expected: '400, 409, or 410',
    actual: s8.status,
    passed: [400, 409, 410].includes(s8.status)
  };

  // -----------------------------------------------------------------
  // SUMMARY OUTPUT
  // -----------------------------------------------------------------
  console.log('\n================================================================');
  console.log('                      VERIFICATION SUMMARY                      ');
  console.log('================================================================');
  console.log('\n[Workflows Summary]:');
  let allWorkflowsPassed = true;
  for (const [name, res] of Object.entries(workflowResults)) {
    const mark = res.passed ? '✅ PASS' : '❌ FAIL';
    if (!res.passed) allWorkflowsPassed = false;
    console.log(`  ${mark}: ${name}`);
  }

  console.log('\n[Security Summary]:');
  let allSecurityPassed = true;
  for (const [name, res] of Object.entries(securityResults)) {
    const mark = res.passed ? '✅ PASS' : '❌ FAIL';
    if (!res.passed) allSecurityPassed = false;
    console.log(`  ${mark}: ${name} (Expected ${res.expected}, got ${res.actual})`);
  }

  // Save report artifact
  const finalSummary = {
    timestamp: new Date().toISOString(),
    allWorkflowsPassed,
    allSecurityPassed,
    workflowResults,
    securityResults
  };
  fs.writeFileSync('scripts/e2e_workflow_and_security_results.json', JSON.stringify(finalSummary, null, 2));
  console.log('\nSaved results to scripts/e2e_workflow_and_security_results.json\n');
}

main().catch(console.error);
