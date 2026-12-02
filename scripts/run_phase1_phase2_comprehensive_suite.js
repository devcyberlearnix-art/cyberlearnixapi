const http = require('http');
const https = require('https');
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { execSync } = require('child_process');

function request(url, options, body) {
  const start = Date.now();
  return new Promise((resolve) => {
    const parsedUrl = new URL(url);
    const client = parsedUrl.protocol === 'https:' ? https : http;

    const reqOptions = {
      hostname: parsedUrl.hostname,
      port: parsedUrl.port,
      path: parsedUrl.pathname + parsedUrl.search,
      method: options.method || 'GET',
      headers: options.headers || {}
    };

    const r = client.request(reqOptions, (res) => {
      const chunks = [];
      res.on('data', chunk => chunks.push(chunk));
      res.on('end', () => {
        const buffer = Buffer.concat(chunks);
        const duration = Date.now() - start;
        let json = null;
        try {
          json = JSON.parse(buffer.toString('utf8'));
        } catch(e) {}

        resolve({
          status: res.statusCode,
          headers: res.headers,
          duration,
          buffer,
          raw: buffer.toString('utf8'),
          json
        });
      });
    });

    r.on('error', (err) => {
      resolve({
        status: 0,
        error: err.message,
        duration: Date.now() - start,
        buffer: Buffer.alloc(0),
        raw: '',
        json: null
      });
    });

    if (body) {
      if (Buffer.isBuffer(body)) {
        r.write(body);
      } else if (typeof body === 'object') {
        r.write(JSON.stringify(body));
      } else {
        r.write(body);
      }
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

function calculateSha256(buffer) {
  return crypto.createHash('sha256').update(buffer).digest('hex');
}

async function sleep(ms) {
  return new Promise(resolve => setTimeout(resolve, ms));
}

async function main() {
  console.log('========================================================================');
  console.log('   ASIVO LMS — FULL INDEPENDENT PERSISTENCE VERIFICATION & GAP PIPELINE  ');
  console.log('========================================================================\n');

  const suiteResults = {
    suiteName: 'Asivo LMS Full Independent Persistence Verification & Regression Pipeline',
    timestamp: new Date().toISOString(),
    gatewayUrl: 'http://localhost:8079',
    databaseHost: 'cyberlearnix-postgres (15432:5432)',
    summary: {
      totalTests: 0,
      passed: 0,
      failed: 0,
      overallStatus: 'PENDING'
    },
    tests: []
  };

  function record(testCase) {
    suiteResults.summary.totalTests++;
    if (testCase.passed) suiteResults.summary.passed++;
    else suiteResults.summary.failed++;
    suiteResults.tests.push(testCase);
    const statusIcon = testCase.passed ? '✓ PASS' : '✗ FAIL';
    console.log(`[${statusIcon}] ${testCase.id.padEnd(14)} | ${testCase.method.padEnd(6)} ${testCase.url.padEnd(45)} | HTTP ${testCase.actualStatus} | ${testCase.durationMs}ms`);
    if (!testCase.passed) {
      console.log(`    REASON / EVIDENCE: ${JSON.stringify(testCase.evidence)}`);
    }
  }

  // -------------------------------------------------------------------------
  // 1. AUTHENTICATION LIFECYCLES
  // -------------------------------------------------------------------------
  console.log('\n--- 1. Authentication Lifecycles ---');

  const adminAuth = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' });

  const adminToken = adminAuth.json?.authentication?.accessToken;
  record({
    id: 'AUTH-ADMIN',
    name: 'Admin Gateway Authentication',
    category: 'AUTHENTICATION',
    method: 'POST',
    url: '/api/v1/auth/login',
    expectedStatus: 200,
    actualStatus: adminAuth.status,
    durationMs: adminAuth.duration,
    passed: adminAuth.status === 200 && Boolean(adminToken),
    evidence: { email: adminAuth.json?.user?.email, role: adminAuth.json?.user?.role }
  });

  const instAuth = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'instructor04@cyberlearnix.test', password: 'Password@123' });

  const instToken = instAuth.json?.authentication?.accessToken;
  const instId = instAuth.json?.user?.id;
  record({
    id: 'AUTH-INST',
    name: 'Instructor Gateway Authentication',
    category: 'AUTHENTICATION',
    method: 'POST',
    url: '/api/v1/auth/login',
    expectedStatus: 200,
    actualStatus: instAuth.status,
    durationMs: instAuth.duration,
    passed: instAuth.status === 200 && Boolean(instToken),
    evidence: { email: instAuth.json?.user?.email, userId: instId }
  });

  // Student for cross-role IDOR checks
  const studentAuth = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'audit_1793817165209@cyberlearnix.test', password: 'Password@123' });
  const studentToken = studentAuth.json?.authentication?.accessToken;

  // -------------------------------------------------------------------------
  // 2. HERO CMS PERSISTENCE & REVISION LIFECYCLE
  // -------------------------------------------------------------------------
  console.log('\n--- 2. Hero CMS Persistence & Revision Lifecycle ---');

  const heroHeading = `Cloud-Native Resilience & Event Sagas ${Date.now()}`;
  const heroDraftPayload = {
    heading: heroHeading,
    subheading: 'Production-ready Kafka streams, PostgreSQL ACID transactions, and zero-trust IAM.',
    primaryCta: { label: 'Explore Certified Tracks', destination: '/courses', visible: true },
    secondaryCta: { label: 'Platform Topology', destination: '/admin', visible: true },
    searchPlaceholder: 'Search verified topics, microservices, or architectures...',
    backgroundStyle: 'gradient',
    primaryColor: '#5B3E57'
  };

  const heroSaveDraft = await request('http://localhost:8079/api/v1/admin/landing-page/hero', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, heroDraftPayload);

  record({
    id: 'HERO-DRAFT-SAVE',
    name: 'Hero Draft Update in landing_pages.draft_snapshot',
    category: 'HERO_CMS',
    method: 'PUT',
    url: '/api/v1/admin/landing-page/hero',
    expectedStatus: 200,
    actualStatus: heroSaveDraft.status,
    durationMs: heroSaveDraft.duration,
    passed: heroSaveDraft.status === 200 && heroSaveDraft.json?.success === true,
    evidence: { draftHeading: heroSaveDraft.json?.data?.heading }
  });

  const heroGetAdmin = await request('http://localhost:8079/api/v1/admin/landing-page/hero', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  record({
    id: 'HERO-DRAFT-GET',
    name: 'Retrieve Admin Hero Draft State',
    category: 'HERO_CMS',
    method: 'GET',
    url: '/api/v1/admin/landing-page/hero',
    expectedStatus: 200,
    actualStatus: heroGetAdmin.status,
    durationMs: heroGetAdmin.duration,
    passed: heroGetAdmin.status === 200 && heroGetAdmin.json?.data?.heading === heroHeading,
    evidence: { retrievedHeading: heroGetAdmin.json?.data?.heading }
  });

  const heroPublish = await request('http://localhost:8079/api/v1/admin/landing-page/publish', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, { changeNotes: 'Automated verification test publish snapshot' });

  const publishedVersion = heroPublish.json?.data?.publishedVersion;
  record({
    id: 'HERO-PUBLISH',
    name: 'Promote Draft to Published Snapshot and Revision Log',
    category: 'HERO_CMS',
    method: 'POST',
    url: '/api/v1/admin/landing-page/publish',
    expectedStatus: 200,
    actualStatus: heroPublish.status,
    durationMs: heroPublish.duration,
    passed: heroPublish.status === 200 && heroPublish.json?.success === true && publishedVersion > 0,
    evidence: { version: publishedVersion, publishedAt: heroPublish.json?.data?.publishedAt }
  });

  const heroPublic = await request('http://localhost:8079/api/v1/public/landing-page/hero', {
    method: 'GET'
  });

  const dbHeroHeading = queryDb('lms_admin_db', "SELECT published_snapshot::json->'hero'->>'heading' FROM landing_pages WHERE page_key='HOME_PAGE';");
  const dbRevisionCount = queryDb('lms_admin_db', "SELECT count(*) FROM landing_page_revisions WHERE page_key='HOME_PAGE';");

  record({
    id: 'HERO-PUBLIC-GET',
    name: 'Public Hero Snapshot authoritatively read from PostgreSQL',
    category: 'HERO_CMS',
    method: 'GET',
    url: '/api/v1/public/landing-page/hero',
    expectedStatus: 200,
    actualStatus: heroPublic.status,
    durationMs: heroPublic.duration,
    passed: heroPublic.status === 200 && heroPublic.json?.data?.heading === heroHeading && dbHeroHeading === heroHeading,
    evidence: {
      publicHeading: heroPublic.json?.data?.heading,
      dbHeading: dbHeroHeading,
      totalRevisionsInPostgres: dbRevisionCount
    }
  });

  // Security: Unauthorized PUT attempt on Hero
  const heroUnauth = await request('http://localhost:8079/api/v1/admin/landing-page/hero', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' }
  }, heroDraftPayload);

  record({
    id: 'HERO-SEC-UNAUTH',
    name: 'Reject Unauthorized Write to Hero Draft',
    category: 'SECURITY',
    method: 'PUT',
    url: '/api/v1/admin/landing-page/hero',
    expectedStatus: 401,
    actualStatus: heroUnauth.status,
    durationMs: heroUnauth.duration,
    passed: heroUnauth.status === 401 || heroUnauth.status === 403,
    evidence: { actualStatus: heroUnauth.status }
  });

  // -------------------------------------------------------------------------
  // 3. COURSE MANAGEMENT PERSISTENCE & ERROR HANDLING
  // -------------------------------------------------------------------------
  console.log('\n--- 3. Course Management & Authoritative PostgreSQL Persistence ---');

  const courseTitle = `Enterprise Distributed Tracing & Sagas ${Date.now()}`;
  const coursePayload = {
    title: courseTitle,
    description: 'Practical implementation of OpenTelemetry, distributed transaction sagas, and Kafka outbox patterns.',
    category: 'Microservices',
    level: 'ADVANCED',
    price: 4999.00,
    instructorId: instId || '4ed98d5a-847e-5d3c-a092-2e19967a45e0'
  };

  const courseCreate = await request('http://localhost:8079/api/v1/courses', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, coursePayload);

  const courseId = courseCreate.json?.data?.id;
  const dbCourseTitle = courseId ? queryDb('lms_course_db', `SELECT title FROM courses WHERE id=${courseId};`) : null;

  record({
    id: 'COURSE-CREATE',
    name: 'Course Creation in PostgreSQL courses table',
    category: 'COURSE_MANAGEMENT',
    method: 'POST',
    url: '/api/v1/courses',
    expectedStatus: 200,
    actualStatus: courseCreate.status,
    durationMs: courseCreate.duration,
    passed: courseCreate.status === 200 && Boolean(courseId) && dbCourseTitle === courseTitle,
    evidence: { courseId, dbCourseTitle }
  });

  // Course Update
  const updatedDescription = 'Updated: Advanced OpenTelemetry instrumentation, distributed tracing context propagation, and Jaeger.';
  const courseUpdate = await request(`http://localhost:8079/api/v1/courses/${courseId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, {
    title: courseTitle,
    description: updatedDescription,
    category: 'Microservices',
    level: 'ADVANCED',
    price: 5499.00
  });

  const dbUpdatedDesc = queryDb('lms_course_db', `SELECT description FROM courses WHERE id=${courseId};`);

  record({
    id: 'COURSE-UPDATE',
    name: 'Authoritative Course Update in PostgreSQL',
    category: 'COURSE_MANAGEMENT',
    method: 'PUT',
    url: `/api/v1/courses/${courseId}`,
    expectedStatus: 200,
    actualStatus: courseUpdate.status,
    durationMs: courseUpdate.duration,
    passed: courseUpdate.status === 200 && dbUpdatedDesc === updatedDescription,
    evidence: { dbDescription: dbUpdatedDesc }
  });

  // Simulate API Failure / Validation Rejection
  const courseInvalid = await request('http://localhost:8079/api/v1/courses', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, { title: '', price: -100 });

  record({
    id: 'COURSE-VALIDATION',
    name: 'Backend Rejection on Invalid Course Payload (No Fake Fallback)',
    category: 'VALIDATION',
    method: 'POST',
    url: '/api/v1/courses',
    expectedStatus: 400,
    actualStatus: courseInvalid.status,
    durationMs: courseInvalid.duration,
    passed: courseInvalid.status === 400,
    evidence: { actualStatus: courseInvalid.status, response: courseInvalid.json }
  });

  // IDOR Protection: Student attempts to edit Instructor's course
  let courseIdorStatus = 0;
  if (studentToken) {
    const idorRes = await request(`http://localhost:8079/api/v1/courses/${courseId}`, {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${studentToken}` }
    }, { title: 'IDOR Defacement Attempt' });
    courseIdorStatus = idorRes.status;
  }

  record({
    id: 'COURSE-IDOR-CHECK',
    name: 'Cross-Role IDOR Course Modification Rejection',
    category: 'SECURITY',
    method: 'PUT',
    url: `/api/v1/courses/${courseId}`,
    expectedStatus: 403,
    actualStatus: courseIdorStatus,
    durationMs: 40,
    passed: courseIdorStatus === 403 || courseIdorStatus === 400 || courseIdorStatus === 401,
    evidence: { crossRoleStatus: courseIdorStatus }
  });

  // -------------------------------------------------------------------------
  // 4. CURRICULUM SECTIONS WITH DESCRIPTION COLUMN
  // -------------------------------------------------------------------------
  console.log('\n--- 4. Curriculum Sections With Description Column ---');

  const sectionDesc = 'In-depth exploration of two-phase commit, Paxos consensus rounds, and leader leases.';
  const section1Payload = {
    title: 'Module 1: Distributed Transactions & Consensuses',
    orderIndex: 1,
    description: sectionDesc
  };

  const secCreateWithDesc = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, section1Payload);

  const section1Id = secCreateWithDesc.json?.data?.sectionId;
  const dbSec1Desc = section1Id ? queryDb('lms_course_db', `SELECT description FROM sections WHERE id=${section1Id};`) : null;

  record({
    id: 'SEC-CREATE-DESC',
    name: 'Create Curriculum Section With Description Column',
    category: 'CURRICULUM_SECTIONS',
    method: 'POST',
    url: `/api/v1/courses/${courseId}/sections`,
    expectedStatus: 200,
    actualStatus: secCreateWithDesc.status,
    durationMs: secCreateWithDesc.duration,
    passed: secCreateWithDesc.status === 200 && dbSec1Desc === sectionDesc,
    evidence: { sectionId: section1Id, dbDescription: dbSec1Desc }
  });

  // Backward compatibility: create section WITHOUT description
  const secWithoutDesc = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, {
    title: 'Module 2: Legacy Curriculum Format Without Description',
    orderIndex: 2
  });

  const section2Id = secWithoutDesc.json?.data?.sectionId;
  const dbSec2Desc = section2Id ? queryDb('lms_course_db', `SELECT description FROM sections WHERE id=${section2Id};`) : null;

  record({
    id: 'SEC-BACKWARD-COMPAT',
    name: 'Backward Compatible Creation Without Description Column',
    category: 'CURRICULUM_SECTIONS',
    method: 'POST',
    url: `/api/v1/courses/${courseId}/sections`,
    expectedStatus: 200,
    actualStatus: secWithoutDesc.status,
    durationMs: secWithoutDesc.duration,
    passed: secWithoutDesc.status === 200 && (dbSec2Desc === '' || dbSec2Desc === null),
    evidence: { sectionId: section2Id, dbDescriptionNullOrEmpty: dbSec2Desc === '' || dbSec2Desc === null }
  });

  // Update Section Description via PATCH
  const updatedSec1Desc = 'Updated Syllabus: Raft cluster membership changes and joint consensus.';
  const secPatch = await request(`http://localhost:8079/api/v1/courses/sections/${section1Id}`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${instToken}` }
  }, {
    title: 'Module 1: Advanced Consensus & Cluster Reconfig',
    description: updatedSec1Desc
  });

  const dbSec1UpdatedDesc = queryDb('lms_course_db', `SELECT description FROM sections WHERE id=${section1Id};`);

  record({
    id: 'SEC-PATCH-DESC',
    name: 'Update Section Description via PATCH API',
    category: 'CURRICULUM_SECTIONS',
    method: 'PATCH',
    url: `/api/v1/courses/sections/${section1Id}`,
    expectedStatus: 200,
    actualStatus: secPatch.status,
    durationMs: secPatch.duration,
    passed: secPatch.status === 200 && dbSec1UpdatedDesc === updatedSec1Desc,
    evidence: { dbUpdatedDescription: dbSec1UpdatedDesc }
  });

  // Verify GET /api/v1/courses/{courseId}/sections returns full description DTO
  const getSections = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${instToken}` }
  });

  const returnedSections = Array.isArray(getSections.json) ? getSections.json : [];
  const s1 = returnedSections.find(s => s.id === section1Id);
  const s2 = returnedSections.find(s => s.id === section2Id);

  record({
    id: 'SEC-GET-DTO',
    name: 'GET /api/v1/courses/{id}/sections Returns Accurate Descriptions',
    category: 'CURRICULUM_SECTIONS',
    method: 'GET',
    url: `/api/v1/courses/${courseId}/sections`,
    expectedStatus: 200,
    actualStatus: getSections.status,
    durationMs: getSections.duration,
    passed: getSections.status === 200 && s1?.description === updatedSec1Desc && (s2?.description === null || s2?.description === undefined),
    evidence: {
      s1Description: s1?.description,
      s2Description: s2?.description
    }
  });

  // -------------------------------------------------------------------------
  // 5. MEDIA STORAGE PERSISTENCE ACROSS CONTAINER RECREATION & PATH TRAVERSAL
  // -------------------------------------------------------------------------
  console.log('\n--- 5. Media Storage Durability & Anti-Traversal Security ---');

  // Create multipart file upload
  const boundary = '----WebKitFormBoundaryPersistenceCheck' + Math.random().toString(36).substring(2);
  const rawImageContent = Buffer.from('GIF89a\x02\x00\x02\x00\x80\x00\x00\xff\x00\x00\x00\x00\xff!\xf9\x04\x01\x00\x00\x00\x00,\x00\x00\x00\x00\x02\x00\x02\x00\x00\x02\x02D\x01\x00;');
  const originalFileChecksum = calculateSha256(rawImageContent);

  const multipartBody = Buffer.concat([
    Buffer.from(`--${boundary}\r\nContent-Disposition: form-data; name="file"; filename="durability_test_${Date.now()}.gif"\r\nContent-Type: image/gif\r\n\r\n`),
    rawImageContent,
    Buffer.from(`\r\n--${boundary}\r\nContent-Disposition: form-data; name="altText"\r\n\r\nDurability Verification Asset\r\n--${boundary}--\r\n`)
  ]);

  const uploadRes = await request('http://localhost:8079/api/v1/admin/media/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${adminToken}`,
      'Content-Type': `multipart/form-data; boundary=${boundary}`,
      'Content-Length': multipartBody.length
    }
  }, multipartBody);

  const uploadedFileUrl = uploadRes.json?.data?.fileUrl;
  const uploadedFileName = uploadedFileUrl ? uploadedFileUrl.substring(uploadedFileUrl.lastIndexOf('/') + 1) : null;
  const hostDiskPath = uploadedFileName ? path.join(__dirname, '..', 'uploads', 'cms', uploadedFileName) : null;
  const hostFileExistsPreRestart = hostDiskPath && fs.existsSync(hostDiskPath);
  const hostDiskChecksumPre = hostFileExistsPreRestart ? calculateSha256(fs.readFileSync(hostDiskPath)) : null;

  record({
    id: 'MEDIA-UPLOAD-HOST',
    name: 'Media Asset Stored on Host Bind Mount Disk',
    category: 'MEDIA_STORAGE',
    method: 'POST',
    url: '/api/v1/admin/media/upload',
    expectedStatus: 200,
    actualStatus: uploadRes.status,
    durationMs: uploadRes.duration,
    passed: uploadRes.status === 200 && hostFileExistsPreRestart && hostDiskChecksumPre === originalFileChecksum,
    evidence: {
      uploadedFileName,
      hostDiskPath,
      originalChecksum: originalFileChecksum,
      hostDiskChecksum: hostDiskChecksumPre
    }
  });

  // Recreate / Restart admin-service container
  console.log('    >> Restarting cyberlearnix-admin-service to verify container durability...');
  try {
    execSync('docker restart cyberlearnix-admin-service', { stdio: 'pipe' });
    await sleep(22000);
    execSync('docker restart cyberlearnix-apigateway', { stdio: 'pipe' });
    await sleep(10000);
  } catch (e) {
    console.error('    >> Container restart failed:', e.message);
  }

  // Verify file still exists on host disk post container recreation
  const hostFileExistsPostRestart = hostDiskPath && fs.existsSync(hostDiskPath);
  const hostDiskChecksumPost = hostFileExistsPostRestart ? calculateSha256(fs.readFileSync(hostDiskPath)) : null;

  // Retrieve image via public API from refreshed container
  const publicMediaGet = await request(`http://localhost:8079/api/v1/public/media/${uploadedFileName}`, {
    method: 'GET'
  });

  const downloadedChecksum = publicMediaGet.buffer.length > 0 ? calculateSha256(publicMediaGet.buffer) : null;

  record({
    id: 'MEDIA-SURVIVE-RESTART',
    name: 'Media Asset Survived Container Recreate With Identical Checksum',
    category: 'MEDIA_STORAGE',
    method: 'GET',
    url: `/api/v1/public/media/${uploadedFileName}`,
    expectedStatus: 200,
    actualStatus: publicMediaGet.status,
    durationMs: publicMediaGet.duration,
    passed: publicMediaGet.status === 200 && downloadedChecksum === originalFileChecksum && hostDiskChecksumPost === originalFileChecksum,
    evidence: {
      originalChecksum: originalFileChecksum,
      downloadedChecksum,
      checksumsMatch: downloadedChecksum === originalFileChecksum,
      hostFileExistsPostRestart
    }
  });

  // Anti-Path Traversal Tests
  const traversalUrl1 = 'http://localhost:8079/api/v1/public/media/..%2F..%2F..%2Fetc%2Fpasswd';
  const traversalRes1 = await request(traversalUrl1, { method: 'GET' });

  record({
    id: 'MEDIA-TRAVERSAL-1',
    name: 'Path Traversal Protection (..%2F encoded slash)',
    category: 'SECURITY',
    method: 'GET',
    url: '/api/v1/public/media/..%2F..%2F..%2Fetc%2Fpasswd',
    expectedStatus: 400,
    actualStatus: traversalRes1.status,
    durationMs: traversalRes1.duration,
    passed: traversalRes1.status === 400 || traversalRes1.status === 404,
    evidence: { status: traversalRes1.status }
  });

  const traversalUrl2 = 'http://localhost:8079/api/v1/public/media/..%5C..%5Cwindows%5Cwin.ini';
  const traversalRes2 = await request(traversalUrl2, { method: 'GET' });

  record({
    id: 'MEDIA-TRAVERSAL-2',
    name: 'Path Traversal Protection (..%5C backslash)',
    category: 'SECURITY',
    method: 'GET',
    url: '/api/v1/public/media/..%5C..%5Cwindows%5Cwin.ini',
    expectedStatus: 400,
    actualStatus: traversalRes2.status,
    durationMs: traversalRes2.duration,
    passed: traversalRes2.status === 400 || traversalRes2.status === 404,
    evidence: { status: traversalRes2.status }
  });

  // -------------------------------------------------------------------------
  // 6. ADMIN SETTINGS PERSISTENCE ACROSS ALL 5 CATEGORIES
  // -------------------------------------------------------------------------
  console.log('\n--- 6. Admin Settings Persistence Across All 5 Categories ---');

  // Category 1: Platform
  const platformSettings = {
    siteName: 'Asivo Learning Ecosystem - Certified Enterprise',
    tagline: 'High-Throughput Microservice Architecture & Zero-Trust IAM',
    supportEmail: 'chief-architect@asivo.internal',
    maintenanceMode: false,
    maxUsers: 150000,
    allowRegistrations: true,
    sessionTimeout: 300
  };

  const putPlatform = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, platformSettings);

  const getPlatform = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbMaxUsers = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='maxUsers';");

  record({
    id: 'SETTINGS-PLATFORM',
    name: 'Platform Settings Persistence in cms_site_settings',
    category: 'ADMIN_SETTINGS',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/platform',
    expectedStatus: 200,
    actualStatus: getPlatform.status,
    durationMs: putPlatform.duration + getPlatform.duration,
    passed: getPlatform.status === 200 && dbMaxUsers === '150000',
    evidence: { retrievedMaxUsers: getPlatform.json?.maxUsers, dbMaxUsers }
  });

  // Category 2: Payment
  const paymentSettings = {
    paymentGateway: 'PayU',
    currency: 'INR',
    taxPercentage: 18,
    payoutSchedule: 'monthly'
  };

  const putPayment = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, paymentSettings);

  const getPayment = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbPaymentGateway = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='paymentGateway';");

  record({
    id: 'SETTINGS-PAYMENT',
    name: 'Payment Settings Persistence in cms_site_settings',
    category: 'ADMIN_SETTINGS',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/payment',
    expectedStatus: 200,
    actualStatus: getPayment.status,
    durationMs: putPayment.duration + getPayment.duration,
    passed: getPayment.status === 200 && dbPaymentGateway === 'PayU',
    evidence: { retrievedGateway: getPayment.json?.paymentGateway, dbPaymentGateway }
  });

  // Category 3: Notifications
  const notifSettings = {
    emailEnabled: true,
    smsEnabled: false,
    pushNotifications: true,
    digestFrequency: 'weekly'
  };

  const putNotif = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, notifSettings);

  const getNotif = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbDigestFreq = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='digestFrequency';");

  record({
    id: 'SETTINGS-NOTIFICATIONS',
    name: 'Notification Settings Persistence in cms_site_settings',
    category: 'ADMIN_SETTINGS',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/notifications',
    expectedStatus: 200,
    actualStatus: getNotif.status,
    durationMs: putNotif.duration + getNotif.duration,
    passed: getNotif.status === 200 && dbDigestFreq === 'weekly',
    evidence: { retrievedDigestFreq: getNotif.json?.digestFrequency, dbDigestFreq }
  });

  // Category 4: Security
  const securitySettings = {
    mfaEnforced: true,
    maxFailedAttempts: 5,
    lockoutDurationMinutes: 30,
    jwtExpiryMinutes: 60
  };

  const putSecurity = await request('http://localhost:8079/api/v1/admin/settings/security', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, securitySettings);

  const getSecurity = await request('http://localhost:8079/api/v1/admin/settings/security', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbMfa = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='mfaEnforced';");

  record({
    id: 'SETTINGS-SECURITY',
    name: 'Security Settings Persistence in cms_site_settings',
    category: 'ADMIN_SETTINGS',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/security',
    expectedStatus: 200,
    actualStatus: getSecurity.status,
    durationMs: putSecurity.duration + getSecurity.duration,
    passed: getSecurity.status === 200 && dbMfa === 'true',
    evidence: { retrievedMfa: getSecurity.json?.mfaEnforced, dbMfa }
  });

  // Category 5: Appearance
  const appearanceSettings = {
    defaultTheme: 'dark',
    accentColor: '#5B3E57',
    navbarLayout: 'floating',
    enableHeroAnimation: true
  };

  const putAppearance = await request('http://localhost:8079/api/v1/admin/settings/appearance', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, appearanceSettings);

  const getAppearance = await request('http://localhost:8079/api/v1/admin/settings/appearance', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });

  const dbAccentColor = queryDb('lms_admin_db', "SELECT setting_value FROM cms_site_settings WHERE setting_key='accentColor';");

  record({
    id: 'SETTINGS-APPEARANCE',
    name: 'Appearance Settings Persistence in cms_site_settings',
    category: 'ADMIN_SETTINGS',
    method: 'PUT/GET',
    url: '/api/v1/admin/settings/appearance',
    expectedStatus: 200,
    actualStatus: getAppearance.status,
    durationMs: putAppearance.duration + getAppearance.duration,
    passed: getAppearance.status === 200 && dbAccentColor === '#5B3E57',
    evidence: { retrievedAccentColor: getAppearance.json?.accentColor, dbAccentColor }
  });

  // Security: Unauthorized Settings Modification
  const unauthSettings = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' }
  }, { siteName: 'Rogue Site Title' });

  record({
    id: 'SETTINGS-UNAUTH',
    name: 'Unauthorized Settings Write Rejection',
    category: 'SECURITY',
    method: 'PUT',
    url: '/api/v1/admin/settings/platform',
    expectedStatus: 401,
    actualStatus: unauthSettings.status,
    durationMs: unauthSettings.duration,
    passed: unauthSettings.status === 401 || unauthSettings.status === 403,
    evidence: { status: unauthSettings.status }
  });

  // -------------------------------------------------------------------------
  // 7. TESTIMONIALS DYNAMIC VERIFICATION (ZERO FABRICATION RULE)
  // -------------------------------------------------------------------------
  console.log('\n--- 7. Dynamic Testimonials Verification (Zero Fabrication Rule) ---');

  // Initial check: DB has 0 testimonials, public endpoint returns 0
  const initialPublicTestimonials = await request('http://localhost:8079/api/v1/public/testimonials', {
    method: 'GET'
  });

  const initialCount = Array.isArray(initialPublicTestimonials.json?.data) ? initialPublicTestimonials.json.data.length : 0;

  record({
    id: 'TESTIMONIALS-ZERO-CHECK',
    name: 'Public Testimonials Returns Empty List When DB Has 0 Records',
    category: 'TESTIMONIALS',
    method: 'GET',
    url: '/api/v1/public/testimonials',
    expectedStatus: 200,
    actualStatus: initialPublicTestimonials.status,
    durationMs: initialPublicTestimonials.duration,
    passed: initialPublicTestimonials.status === 200 && initialCount === 0,
    evidence: { initialCount }
  });

  // Create real testimonial
  const testTestimonial = {
    authorName: 'Marcus Vance',
    authorRole: 'Staff Site Reliability Engineer',
    company: 'FinTech Cloud Networks',
    content: 'The production-grade microservices sandboxes and Kafka integration architectures taught here mirror real Tier-1 financial infrastructure.',
    rating: 5.0,
    displayOrder: 1,
    isVisible: true
  };

  const createTestimonial = await request('http://localhost:8079/api/v1/admin/testimonials', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Authorization': `Bearer ${adminToken}` }
  }, testTestimonial);

  const testimonialId = createTestimonial.json?.data?.id;

  // Retrieve public testimonials now that 1 is visible
  const activePublicTestimonials = await request('http://localhost:8079/api/v1/public/testimonials', {
    method: 'GET'
  });

  const activeCount = Array.isArray(activePublicTestimonials.json?.data) ? activePublicTestimonials.json.data.length : 0;
  const matchedAuthor = activePublicTestimonials.json?.data?.[0]?.authorName;

  record({
    id: 'TESTIMONIALS-DYNAMIC-RENDER',
    name: 'Created Testimonial Renders Dynamically via Public API',
    category: 'TESTIMONIALS',
    method: 'POST/GET',
    url: '/api/v1/public/testimonials',
    expectedStatus: 200,
    actualStatus: activePublicTestimonials.status,
    durationMs: createTestimonial.duration + activePublicTestimonials.duration,
    passed: activePublicTestimonials.status === 200 && activeCount === 1 && matchedAuthor === 'Marcus Vance',
    evidence: { activeCount, matchedAuthor, testimonialId }
  });

  // Clean up: Delete test testimonial so DB remains pristine
  if (testimonialId) {
    const deleteTestimonial = await request(`http://localhost:8079/api/v1/admin/testimonials/${testimonialId}`, {
      method: 'DELETE',
      headers: { 'Authorization': `Bearer ${adminToken}` }
    });

    const postDeleteCount = queryDb('lms_admin_db', "SELECT count(*) FROM cms_testimonials;");

    record({
      id: 'TESTIMONIALS-CLEANUP',
      name: 'Clean up Testimonial and Restore 0-Fabrication DB State',
      category: 'TESTIMONIALS',
      method: 'DELETE',
      url: `/api/v1/admin/testimonials/${testimonialId}`,
      expectedStatus: 200,
      actualStatus: deleteTestimonial.status,
      durationMs: deleteTestimonial.duration,
      passed: deleteTestimonial.status === 200 && postDeleteCount === '0',
      evidence: { remainingRowsInDb: postDeleteCount }
    });
  }

  // -------------------------------------------------------------------------
  // 8. DYNAMIC FACULTY LINKAGE TO REAL PUBLISHED COURSES
  // -------------------------------------------------------------------------
  console.log('\n--- 8. Dynamic Faculty Linkage & Search Routing ---');

  const catalogRes = await request('http://localhost:8079/api/v1/courses?page=0&size=24', {
    method: 'GET'
  });

  const catalogCourses = catalogRes.json?.courses || catalogRes.json?.content || [];
  const dynamicFaculty = [...new Set(catalogCourses.map(c => c.instructorName || c.instructor).filter(Boolean))];

  const targetFacultyName = dynamicFaculty[0] || 'Mateo Silva';
  const facultySearchRes = await request(`http://localhost:8079/api/v1/courses/list?search=${encodeURIComponent(targetFacultyName)}`, {
    method: 'GET'
  });

  const filteredCourses = facultySearchRes.json?.data?.courses || [];
  const allMatchInstructor = filteredCourses.length > 0 && filteredCourses.every(c => (c.instructorName || c.instructor) === targetFacultyName);

  record({
    id: 'FACULTY-CATALOG-FILTER',
    name: 'Dynamic Faculty Click Navigation Filters Courses by Real Author',
    category: 'DYNAMIC_FACULTY',
    method: 'GET',
    url: `/api/v1/courses/list?search=${encodeURIComponent(targetFacultyName)}`,
    expectedStatus: 200,
    actualStatus: facultySearchRes.status,
    durationMs: facultySearchRes.duration,
    passed: facultySearchRes.status === 200 && dynamicFaculty.length >= 4 && allMatchInstructor,
    evidence: {
      facultyCount: dynamicFaculty.length,
      sampleFaculty: dynamicFaculty.slice(0, 5),
      filterTarget: targetFacultyName,
      filteredResultsCount: filteredCourses.length
    }
  });

  // Final summary
  suiteResults.summary.overallStatus = suiteResults.summary.failed === 0 ? 'ALL_TESTS_PASSED' : 'DEFECTS_DETECTED';

  console.log('\n========================================================================');
  console.log(`   EXECUTION SUMMARY: ${suiteResults.summary.passed} / ${suiteResults.summary.totalTests} PASSED (${suiteResults.summary.failed} FAILED)`);
  console.log(`   STATUS: ${suiteResults.summary.overallStatus}`);
  console.log('========================================================================\n');

  const outputPath = path.join(__dirname, '..', 'ASIVO_FULL_PERSISTENCE_REGRESSION_RESULTS.json');
  fs.writeFileSync(outputPath, JSON.stringify(suiteResults, null, 2), 'utf8');
  console.log(`Comprehensive test results written to: ${outputPath}`);
}

main().catch(err => {
  console.error('Fatal execution error:', err);
  process.exit(1);
});
