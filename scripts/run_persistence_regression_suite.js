const http = require('http');
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

function request(url, options, body) {
  const start = Date.now();
  return new Promise((resolve) => {
    const r = http.request(url, options, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        const duration = Date.now() - start;
        let json = null;
        try { json = JSON.parse(data); } catch(e) {}
        resolve({
          status: res.statusCode,
          headers: res.headers,
          duration,
          raw: data,
          json
        });
      });
    });
    r.on('error', (err) => {
      resolve({
        status: 0,
        error: err.message,
        duration: Date.now() - start,
        raw: '',
        json: null
      });
    });
    if (body) {
      if (typeof body === 'object' && !Buffer.isBuffer(body) && !(typeof body === 'string')) {
        body = JSON.stringify(body);
      }
      r.write(body);
    }
    r.end();
  });
}

function queryDb(db, query) {
  try {
    const cmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${db} -t -A -c "${query.replace(/"/g, '\\"')}"`;
    return execSync(cmd, { encoding: 'utf-8' }).trim();
  } catch (e) {
    return 'DB_QUERY_ERROR: ' + e.message;
  }
}

async function runRegressionSuite() {
  console.log('================================================================');
  console.log('   ASIVO LMS — PLATFORM DATABASE PERSISTENCE REGRESSION SUITE   ');
  console.log('================================================================\n');

  const results = {
    suiteTimestamp: new Date().toISOString(),
    gatewayBaseUrl: 'http://localhost:8079',
    databaseHost: 'cyberlearnix-postgres (15432:5432)',
    summary: {
      totalTests: 0,
      passed: 0,
      failed: 0,
      status: 'PENDING'
    },
    tests: []
  };

  function recordTest(testCase) {
    results.summary.totalTests++;
    if (testCase.passed) results.summary.passed++;
    else results.summary.failed++;
    results.tests.push(testCase);
    console.log(`[${testCase.passed ? 'PASS' : 'FAIL'}] ${testCase.id} - ${testCase.name} (HTTP ${testCase.actualStatus}, ${testCase.durationMs}ms)`);
  }

  // 1. Authenticate Admin
  console.log('--- 1. Authenticating Admin ---');
  const adminLogin = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' });

  const adminToken = adminLogin.json?.authentication?.accessToken;
  recordTest({
    id: 'AUTH-01',
    name: 'Main Admin Authentication via Gateway',
    method: 'POST',
    url: '/api/v1/auth/login',
    expectedStatus: 200,
    actualStatus: adminLogin.status,
    durationMs: adminLogin.duration,
    passed: adminLogin.status === 200 && Boolean(adminToken),
    evidence: { userEmail: adminLogin.json?.user?.email, role: adminLogin.json?.user?.role }
  });

  // 2. Authenticate Instructor
  console.log('\n--- 2. Authenticating Instructor ---');
  const instLogin = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'instructor04@cyberlearnix.test', password: 'Password@123' });

  const instToken = instLogin.json?.authentication?.accessToken;
  recordTest({
    id: 'AUTH-02',
    name: 'Instructor Authentication via Gateway',
    method: 'POST',
    url: '/api/v1/auth/login',
    expectedStatus: 200,
    actualStatus: instLogin.status,
    durationMs: instLogin.duration,
    passed: instLogin.status === 200 && Boolean(instToken),
    evidence: { userEmail: instLogin.json?.user?.email, role: instLogin.json?.user?.role }
  });

  // 3. Hero Persistence Verification
  console.log('\n--- 3. Testing Hero CMS Persistence ---');
  const heroPutPayload = {
    heading: 'Engineered for Real Microservices Resilience',
    subheading: 'Master production-grade distributed architectures with genuine database-per-service isolation.',
    primaryCta: { label: 'Explore Verified Curriculum', destination: '/courses', visible: true },
    secondaryCta: { label: 'Admin Command Matrix', destination: '/admin/command-center', visible: true },
    searchPlaceholder: 'Search topics, Kafka streams, or PostgreSQL topologies...',
    backgroundStyle: 'mesh',
    primaryColor: '#5B3E57'
  };

  const heroPutRes = await request('http://localhost:8079/api/v1/admin/landing-page/hero', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, heroPutPayload);

  recordTest({
    id: 'HERO-01',
    name: 'PUT /api/v1/admin/landing-page/hero (Draft Persistence)',
    method: 'PUT',
    url: '/api/v1/admin/landing-page/hero',
    expectedStatus: 200,
    actualStatus: heroPutRes.status,
    durationMs: heroPutRes.duration,
    passed: heroPutRes.status === 200 && heroPutRes.json?.success === true,
    evidence: { draftHeading: heroPutRes.json?.data?.heading }
  });

  const heroPublishRes = await request('http://localhost:8079/api/v1/admin/landing-page/publish', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, { changeNotes: 'Automated persistence regression test run' });

  recordTest({
    id: 'HERO-02',
    name: 'POST /api/v1/admin/landing-page/publish (PostgreSQL Snapshot Incremented)',
    method: 'POST',
    url: '/api/v1/admin/landing-page/publish',
    expectedStatus: 200,
    actualStatus: heroPublishRes.status,
    durationMs: heroPublishRes.duration,
    passed: heroPublishRes.status === 200 && heroPublishRes.json?.success === true,
    evidence: { version: heroPublishRes.json?.data?.version, publishedAt: heroPublishRes.json?.data?.publishedAt }
  });

  const heroPublicRes = await request('http://localhost:8079/api/v1/public/landing-page/hero', {
    method: 'GET'
  });

  const heroDbRecord = queryDb('lms_admin_db', "SELECT published_snapshot::json->'hero'->>'heading' FROM landing_pages WHERE page_key='HOME_PAGE';");

  recordTest({
    id: 'HERO-03',
    name: 'GET /api/v1/public/landing-page/hero (PostgreSQL Authoritative Source)',
    method: 'GET',
    url: '/api/v1/public/landing-page/hero',
    expectedStatus: 200,
    actualStatus: heroPublicRes.status,
    durationMs: heroPublicRes.duration,
    passed: heroPublicRes.status === 200 && heroDbRecord === 'Engineered for Real Microservices Resilience',
    evidence: {
      publicHeading: heroPublicRes.json?.data?.heading,
      dbAuthoritativeHeading: heroDbRecord
    }
  });

  // 4. Course LocalStorage Removal Verification
  console.log('\n--- 4. Course Creation and PostgreSQL Persistence ---');
  const coursePayload = {
    title: 'Distributed Consensus & Raft Protocols ' + Date.now(),
    description: 'Comprehensive study of distributed consensus, state machine replication, and leader election.',
    category: 'Distributed Systems',
    level: 'ADVANCED',
    price: 3499.00,
    instructorId: '4ed98d5a-847e-5d3c-a092-2e19967a45e0'
  };

  const courseCreateRes = await request('http://localhost:8079/api/v1/courses', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${instToken}`
    }
  }, coursePayload);

  const courseId = courseCreateRes.json?.data?.id;
  const courseDbRecord = courseId ? queryDb('lms_course_db', `SELECT title FROM courses WHERE id=${courseId};`) : null;

  recordTest({
    id: 'COURSE-01',
    name: 'POST /api/v1/courses (Authoritative Creation in PostgreSQL)',
    method: 'POST',
    url: '/api/v1/courses',
    expectedStatus: 200,
    actualStatus: courseCreateRes.status,
    durationMs: courseCreateRes.duration,
    passed: courseCreateRes.status === 200 && Boolean(courseId) && courseDbRecord === coursePayload.title,
    evidence: {
      createdCourseId: courseId,
      dbTitleMatch: courseDbRecord === coursePayload.title
    }
  });

  // 5. Section Creation with Description Fix
  console.log('\n--- 5. Section Creation with Description Column ---');
  const sectionPayload = {
    title: 'Module 1: Byzantine Fault Tolerance & Quorums',
    orderIndex: 1,
    description: 'Mathematical proof and network simulation of Paxos and Raft under 33% packet drop.'
  };

  const sectionCreateRes = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${instToken}`
    }
  }, sectionPayload);

  const sectionId = sectionCreateRes.json?.data?.sectionId;
  const sectionDbRecord = sectionId ? queryDb('lms_course_db', `SELECT description FROM sections WHERE id=${sectionId};`) : null;

  recordTest({
    id: 'SECTION-01',
    name: 'POST /api/v1/courses/{id}/sections (With description column)',
    method: 'POST',
    url: `/api/v1/courses/${courseId}/sections`,
    expectedStatus: 200,
    actualStatus: sectionCreateRes.status,
    durationMs: sectionCreateRes.duration,
    passed: sectionCreateRes.status === 200 && sectionDbRecord === sectionPayload.description,
    evidence: {
      sectionId,
      dbDescription: sectionDbRecord
    }
  });

  const getSectionsRes = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${instToken}` }
  });

  recordTest({
    id: 'SECTION-02',
    name: 'GET /api/v1/courses/{id}/sections (Description Returned in DTO)',
    method: 'GET',
    url: `/api/v1/courses/${courseId}/sections`,
    expectedStatus: 200,
    actualStatus: getSectionsRes.status,
    durationMs: getSectionsRes.duration,
    passed: getSectionsRes.status === 200 && Array.isArray(getSectionsRes.json) && getSectionsRes.json[0]?.description === sectionPayload.description,
    evidence: {
      sectionsCount: getSectionsRes.json?.length,
      firstSectionDescription: getSectionsRes.json?.[0]?.description
    }
  });

  // 6. Durable Media Storage Across Container Recreation
  console.log('\n--- 6. Durable Media Upload & Host Volume Binding ---');
  const boundary = '----WebKitFormBoundary' + Math.random().toString(36).substring(2);
  const testGif = Buffer.from('GIF89a\x01\x00\x01\x00\x80\x00\x00\xff\xff\xff\x00\x00\x00!\xf9\x04\x01\x00\x00\x00\x00,\x00\x00\x00\x00\x01\x00\x01\x00\x00\x02\x02D\x01\x00;');
  let multipartBody = Buffer.concat([
    Buffer.from(`--${boundary}\r\nContent-Disposition: form-data; name="file"; filename="durability_check.gif"\r\nContent-Type: image/gif\r\n\r\n`),
    testGif,
    Buffer.from(`\r\n--${boundary}\r\nContent-Disposition: form-data; name="altText"\r\n\r\nDurability Check Asset\r\n--${boundary}--\r\n`)
  ]);

  const mediaUploadRes = await request('http://localhost:8079/api/v1/admin/media/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${adminToken}`,
      'Content-Type': `multipart/form-data; boundary=${boundary}`,
      'Content-Length': multipartBody.length
    }
  }, multipartBody);

  const mediaUrl = mediaUploadRes.json?.data?.fileUrl;
  const mediaFileName = mediaUrl ? mediaUrl.split('/').pop() : null;
  const hostFilePath = mediaFileName ? path.join(__dirname, '..', 'uploads', 'cms', mediaFileName) : null;
  const fileExistsOnHost = hostFilePath ? fs.existsSync(hostFilePath) : false;

  recordTest({
    id: 'MEDIA-01',
    name: 'POST /api/v1/admin/media/upload (Durable Host Disk Binding)',
    method: 'POST',
    url: '/api/v1/admin/media/upload',
    expectedStatus: 200,
    actualStatus: mediaUploadRes.status,
    durationMs: mediaUploadRes.duration,
    passed: mediaUploadRes.status === 200 && fileExistsOnHost,
    evidence: {
      mediaUrl,
      hostFilePath,
      fileExistsOnHost
    }
  });

  const mediaGetRes = await request(`http://localhost:8079/api/v1/public/media/${mediaFileName}`, {
    method: 'GET'
  });

  recordTest({
    id: 'MEDIA-02',
    name: 'GET /api/v1/public/media/{fileName} (Streamed from Host Volume)',
    method: 'GET',
    url: `/api/v1/public/media/${mediaFileName}`,
    expectedStatus: 200,
    actualStatus: mediaGetRes.status,
    durationMs: mediaGetRes.duration,
    passed: mediaGetRes.status === 200 && mediaGetRes.headers['content-type'] === 'image/gif',
    evidence: {
      contentType: mediaGetRes.headers['content-type'],
      contentLength: mediaGetRes.headers['content-length']
    }
  });

  // 7. Admin Settings API Endpoints
  console.log('\n--- 7. Admin Settings API Persistence ---');
  // Platform
  const putPlatformRes = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, {
    siteName: 'Asivo Learning Ecosystem - Production Certified',
    tagline: 'High-Stakes Distributed Architecture',
    supportEmail: 'director@asivo.internal',
    maintenanceMode: false,
    maxUsers: 95000,
    allowRegistrations: true,
    sessionTimeout: 240
  });

  const getPlatformRes = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbPlatformMaxUsers = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='maxUsers';");

  recordTest({
    id: 'SETTINGS-01',
    name: 'Admin Platform Settings GET/PUT Persistence in cms_site_settings',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/platform',
    expectedStatus: 200,
    actualStatus: getPlatformRes.status,
    durationMs: putPlatformRes.duration + getPlatformRes.duration,
    passed: getPlatformRes.status === 200 && dbPlatformMaxUsers === '95000',
    evidence: {
      siteName: getPlatformRes.json?.siteName,
      maxUsers: getPlatformRes.json?.maxUsers,
      dbAuthoritativeValue: dbPlatformMaxUsers
    }
  });

  // Payment
  const putPaymentRes = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, {
    paymentGateway: 'PayU',
    currency: 'INR',
    taxPercentage: 18,
    payoutSchedule: 'weekly'
  });

  const getPaymentRes = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbPaymentGateway = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='paymentGateway';");

  recordTest({
    id: 'SETTINGS-02',
    name: 'Admin Payment Settings GET/PUT Persistence in cms_site_settings',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/payment',
    expectedStatus: 200,
    actualStatus: getPaymentRes.status,
    durationMs: putPaymentRes.duration + getPaymentRes.duration,
    passed: getPaymentRes.status === 200 && dbPaymentGateway === 'PayU',
    evidence: {
      gateway: getPaymentRes.json?.paymentGateway,
      dbAuthoritativeValue: dbPaymentGateway
    }
  });

  // Notifications
  const putNotifRes = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, {
    emailEnabled: true,
    smsEnabled: false,
    pushNotifications: true,
    digestFrequency: 'daily'
  });

  const getNotifRes = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbDigestFrequency = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='digestFrequency';");

  recordTest({
    id: 'SETTINGS-03',
    name: 'Admin Notification Settings GET/PUT Persistence in cms_site_settings',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/notifications',
    expectedStatus: 200,
    actualStatus: getNotifRes.status,
    durationMs: putNotifRes.duration + getNotifRes.duration,
    passed: getNotifRes.status === 200 && dbDigestFrequency === 'daily',
    evidence: {
      digestFrequency: getNotifRes.json?.digestFrequency,
      dbAuthoritativeValue: dbDigestFrequency
    }
  });

  // 8. Public Dynamic Discovery of Real Instructors
  console.log('\n--- 8. Public Dynamic Instructor Discovery ---');
  const publicCoursesRes = await request('http://localhost:8079/api/v1/courses?page=0&size=24', {
    method: 'GET'
  });

  const courses = publicCoursesRes.json?.courses || publicCoursesRes.json?.content || [];
  const instructorNames = [...new Set(courses.map(c => c.instructorName || c.instructor).filter(Boolean))];

  recordTest({
    id: 'FACULTY-01',
    name: 'Public Course Catalog Real Instructor Linkage',
    method: 'GET',
    url: '/api/v1/courses',
    expectedStatus: 200,
    actualStatus: publicCoursesRes.status,
    durationMs: publicCoursesRes.duration,
    passed: publicCoursesRes.status === 200 && instructorNames.length >= 4,
    evidence: {
      verifiedInstructorsCount: instructorNames.length,
      sampleInstructors: instructorNames.slice(0, 5)
    }
  });

  // Final summary calculation
  results.summary.status = results.summary.failed === 0 ? 'ALL_TESTS_PASSED' : 'FAILURES_DETECTED';

  console.log('\n================================================================');
  console.log(`   EXECUTION SUMMARY: ${results.summary.passed}/${results.summary.totalTests} PASSED (${results.summary.failed} FAILED)`);
  console.log(`   STATUS: ${results.summary.status}`);
  console.log('================================================================\n');

  // Save regression results json
  const outPath = path.join(__dirname, '..', 'ASIVO_PERSISTENCE_REGRESSION_RESULTS.json');
  fs.writeFileSync(outPath, JSON.stringify(results, null, 2));
  console.log('Regression results written to:', outPath);
}

runRegressionSuite().catch(err => {
  console.error('Fatal suite error:', err);
  process.exit(1);
});
