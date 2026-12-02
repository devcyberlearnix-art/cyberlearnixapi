const http = require('http');
const { execSync } = require('child_process');

function request(options, data = null) {
  return new Promise((resolve, reject) => {
    if (!options.headers) options.headers = {};
    let postData = null;
    if (data) {
      postData = typeof data === 'string' ? data : JSON.stringify(data);
      options.headers['Content-Type'] = 'application/json';
      options.headers['Content-Length'] = Buffer.byteLength(postData);
    }
    const req = http.request(options, (res) => {
      let body = '';
      res.on('data', chunk => body += chunk);
      res.on('end', () => {
        let json = null;
        try { json = JSON.parse(body); } catch(e) {}
        resolve({ status: res.statusCode, headers: res.headers, body: json || body });
      });
    });
    req.on('error', reject);
    if (postData) {
      req.write(postData);
    }
    req.end();
  });
}

async function runPersistenceTest() {
  console.log('=== STARTING AUDIT PERSISTENCE LIFECYCLE TEST ===');
  const results = {};

  // 1. Admin Login
  console.log('\n1. Logging in as Main Admin...');
  const loginRes = await request({
    hostname: 'localhost',
    port: 8079,
    path: '/api/v1/auth/login',
    method: 'POST'
  }, { email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' });

  const adminToken = loginRes.body?.authentication?.accessToken;
  console.log('Admin login status:', loginRes.status, '| Token acquired:', Boolean(adminToken));
  results.adminLogin = { status: loginRes.status, passed: loginRes.status === 200 && Boolean(adminToken) };

  // 2. Banner Lifecycle
  console.log('\n2. Testing Banner Lifecycle...');
  const testBannerPayload = {
    title: 'Audit Persistence Verification Banner ' + Date.now(),
    description: 'Verifying PostgreSQL persistence across Docker restarts',
    imageUrl: 'https://drive.google.com/uc?id=1test_banner_persistence',
    mobileImageUrl: 'https://drive.google.com/uc?id=1test_banner_persistence',
    altText: 'Audit Banner',
    ctaText: 'Explore System',
    ctaUrl: '/courses',
    displayOrder: 999,
    status: 'ACTIVE',
    targetType: 'EXTERNAL_URL',
    overlayType: 'GRADIENT',
    overlayColor: '#070709',
    overlayOpacity: 80,
    gradientDirection: 'LEFT_TO_RIGHT',
    headingColor: '#FFFEFA',
    descriptionColor: '#EAE5DC',
    textShadowEnabled: true,
    contentAlignment: 'LEFT',
    verticalAlignment: 'CENTER'
  };

  const createBannerRes = await request({
    hostname: 'localhost',
    port: 8079,
    path: '/api/v1/admin/banners',
    method: 'POST',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  }, testBannerPayload);

  const bannerId = createBannerRes.body?.data?.id || createBannerRes.body?.id;
  console.log('Banner creation status:', createBannerRes.status, '| Created ID:', bannerId);
  results.bannerCreation = { status: createBannerRes.status, bannerId, passed: (createBannerRes.status === 200 || createBannerRes.status === 201) && Boolean(bannerId) };

  // Verify in DB
  if (bannerId) {
    const dbBanner = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -t -c "SELECT id, title, status FROM banners WHERE id = ${bannerId};"`).toString().trim();
    console.log('PostgreSQL Banner Query Result:', dbBanner);
    results.bannerDbQuery = { dbBanner, passed: dbBanner.includes(String(bannerId)) };
  }

  // 3. Course Lifecycle
  console.log('\n3. Testing Course Lifecycle...');
  const testCoursePayload = {
    title: 'Audit Persistence Verification Course ' + Date.now(),
    description: 'Comprehensive test of relational persistence in lms_course_db',
    category: 'Cloud Computing',
    level: 'Advanced',
    language: 'English',
    price: 499.00,
    status: 'PUBLISHED',
    instructorId: '4ed98d5a-847e-5d3c-a092-2e19967a45e0'
  };

  const createCourseRes = await request({
    hostname: 'localhost',
    port: 8079,
    path: '/api/v1/courses',
    method: 'POST',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  }, testCoursePayload);

  const courseId = createCourseRes.body?.data?.id || createCourseRes.body?.id;
  console.log('Course creation status:', createCourseRes.status, '| Created Course ID:', courseId);
  results.courseCreation = { status: createCourseRes.status, courseId, passed: (createCourseRes.status === 200 || createCourseRes.status === 201) && Boolean(courseId) };

  let sectionId = null;
  let lectureId = null;

  if (courseId) {
    // Create Section
    console.log('\nCreating Section for Course', courseId);
    const createSectionRes = await request({
      hostname: 'localhost',
      port: 8079,
      path: `/api/v1/courses/${courseId}/sections`,
      method: 'POST',
      headers: { 'Authorization': `Bearer ${adminToken}` }
    }, {
      title: 'Audit Architecture Section 1',
      description: 'Foundational persistence models',
      orderIndex: 1
    });

    sectionId = createSectionRes.body?.data?.id || createSectionRes.body?.id;
    console.log('Section creation status:', createSectionRes.status, '| Created Section ID:', sectionId);
    results.sectionCreation = { status: createSectionRes.status, sectionId, passed: Boolean(sectionId) };

    if (sectionId) {
      // Create Lecture
      console.log('Creating Lecture for Section', sectionId);
      const createLectureRes = await request({
        hostname: 'localhost',
        port: 8079,
        path: `/api/v1/courses/${courseId}/sections/${sectionId}/lectures`,
        method: 'POST',
        headers: { 'Authorization': `Bearer ${adminToken}` }
      }, {
        title: 'Audit Lecture 1.1: Relational Schema Governance',
        description: 'PostgreSQL ACID verification',
        lectureOrder: 1,
        duration: 360,
        videoUrl: 'https://example.com/videos/audit-101.mp4',
        isPreview: true
      });

      lectureId = createLectureRes.body?.data?.id || createLectureRes.body?.id;
      console.log('Lecture creation status:', createLectureRes.status, '| Created Lecture ID:', lectureId);
      results.lectureCreation = { status: createLectureRes.status, lectureId, passed: Boolean(lectureId) };
    }

    // Verify Course in DB
    const dbCourse = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -t -c "SELECT id, title, status FROM courses WHERE id = ${courseId};"`).toString().trim();
    console.log('PostgreSQL Course Query Result:', dbCourse);
    results.courseDbQuery = { dbCourse, passed: dbCourse.includes(String(courseId)) };
  }

  // 4. Safe Container Restart Test
  console.log('\n4. Testing Safe Container Restart (cyberlearnix-course-service)...');
  execSync('docker restart cyberlearnix-course-service');
  console.log('Restarted container, waiting 15s for health check...');
  await new Promise(r => setTimeout(r, 15000));

  // 5. Verification after restart
  console.log('\n5. Verifying records after container restart...');
  if (bannerId) {
    const getBannerRes = await request({
      hostname: 'localhost',
      port: 8079,
      path: `/api/v1/banners`,
      method: 'GET'
    });
    const bannerList = getBannerRes.body?.data || [];
    const foundBanner = bannerList.some(b => String(b.id) === String(bannerId));
    console.log('Banner present after restart:', foundBanner);
    results.bannerAfterRestart = { foundBanner, passed: foundBanner };
  }

  if (courseId) {
    const getCourseRes = await request({
      hostname: 'localhost',
      port: 8079,
      path: `/api/v1/courses/${courseId}`,
      method: 'GET'
    });
    const retrievedCourseId = getCourseRes.body?.data?.id || getCourseRes.body?.id;
    const courseIntact = String(retrievedCourseId) === String(courseId);
    console.log('Course present after restart:', courseIntact, '| Status:', getCourseRes.status);
    results.courseAfterRestart = { status: getCourseRes.status, courseIntact, passed: courseIntact };
  }

  console.log('\n=== PERSISTENCE AUDIT LIFECYCLE SUMMARY ===');
  console.log(JSON.stringify(results, null, 2));

  // Clean up test banner and course to maintain database purity
  if (bannerId) {
    execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -c "DELETE FROM banners WHERE id = ${bannerId};"`);
    console.log(`Cleaned up test banner ${bannerId}`);
  }
  if (courseId) {
    if (lectureId) execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -c "DELETE FROM lectures WHERE id = ${lectureId};"`);
    if (sectionId) execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -c "DELETE FROM sections WHERE id = ${sectionId};"`);
    execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -c "DELETE FROM courses WHERE id = ${courseId};"`);
    console.log(`Cleaned up test course ${courseId}`);
  }

  return results;
}

runPersistenceTest().catch(console.error);
