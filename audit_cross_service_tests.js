const BASE_URL = 'http://localhost:8079';

async function runAudit() {
  console.log('================================================================');
  console.log('   CROSS-ROLE & CROSS-SERVICE UNIFIED PROFILE API AUDIT SUITE    ');
  console.log('================================================================\n');

  // 1. Authenticate Admin
  let adminToken = null;
  const adminLoginRes = await fetch(`${BASE_URL}/api/v1/admin/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' })
  });
  const adminLoginData = await adminLoginRes.json();
  adminToken = adminLoginData.authentication?.accessToken || adminLoginData.data?.token;
  console.log(`[AUTH] Admin login: ${adminLoginRes.status} — Token prefix: ${adminToken?.substring(0, 20)}...`);

  // 2. Authenticate Instructor
  let instructorToken = null;
  const instLoginRes = await fetch(`${BASE_URL}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'v27_applicant_1793621752200@cyberlearnix.com', password: 'Password@123' })
  });
  const instLoginData = await instLoginRes.json();
  instructorToken = instLoginData.authentication?.accessToken || instLoginData.accessToken;
  console.log(`[AUTH] Instructor login: ${instLoginRes.status} — Token prefix: ${instructorToken?.substring(0, 20)}...\n`);

  // ==============================================================
  // TEST SECTION 1: INSTRUCTOR accessing User Service Unified APIs
  // ==============================================================
  console.log('--- SECTION 1: INSTRUCTOR on User Service Unified APIs (/api/v1/users/me) ---');
  
  // 1A. GET /users/me
  const instGetMe = await fetch(`${BASE_URL}/api/v1/users/me`, {
    headers: { 'Authorization': `Bearer ${instructorToken}` }
  });
  const instGetMeBody = await instGetMe.json();
  console.log(`1A. GET /api/v1/users/me (Instructor): Status ${instGetMe.status}`);
  console.log(`    Response data.email: ${instGetMeBody?.data?.email}, role: ${instGetMeBody?.data?.role}, name: ${instGetMeBody?.data?.name}`);

  // 1B. PUT /users/me
  const instPutMe = await fetch(`${BASE_URL}/api/v1/users/me`, {
    method: 'PUT',
    headers: { 'Authorization': `Bearer ${instructorToken}`, 'Content-Type': 'application/json' },
    body: JSON.stringify({ firstName: 'Elena', lastName: 'Rostova', mobile: '+919988776655' })
  });
  const instPutMeBody = await instPutMe.json();
  console.log(`1B. PUT /api/v1/users/me (Instructor): Status ${instPutMe.status}`);
  console.log(`    Success: ${instPutMeBody?.success}, Message: ${instPutMeBody?.message}`);

  // ==============================================================
  // TEST SECTION 2: ADMIN accessing User Service Unified APIs
  // ==============================================================
  console.log('\n--- SECTION 2: ADMIN on User Service Unified APIs (/api/v1/users/me) ---');

  // 2A. GET /users/me with Admin Token
  const adminGetMe = await fetch(`${BASE_URL}/api/v1/users/me`, {
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });
  let adminGetMeBody = null;
  try { adminGetMeBody = await adminGetMe.json(); } catch(e) {}
  console.log(`2A. GET /api/v1/users/me (Admin Token): Status ${adminGetMe.status}`);
  console.log(`    Body: ${JSON.stringify(adminGetMeBody)}`);

  // 2B. PUT /users/me with Admin Token
  const adminPutMe = await fetch(`${BASE_URL}/api/v1/users/me`, {
    method: 'PUT',
    headers: { 'Authorization': `Bearer ${adminToken}`, 'Content-Type': 'application/json' },
    body: JSON.stringify({ firstName: 'DevAdmin', lastName: 'Lead', mobile: '+919182602591' })
  });
  let adminPutMeBody = null;
  try { adminPutMeBody = await adminPutMe.json(); } catch(e) {}
  console.log(`2B. PUT /api/v1/users/me (Admin Token): Status ${adminPutMe.status}`);
  console.log(`    Body: ${JSON.stringify(adminPutMeBody)}`);

  // 2C. PUT /users/me/photo with Admin Token
  const dummyPng = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==', 'base64');
  const form = new FormData();
  form.append('file', new Blob([dummyPng], { type: 'image/png' }), 'test.png');
  const adminPhotoMe = await fetch(`${BASE_URL}/api/v1/users/me/photo`, {
    method: 'PUT',
    headers: { 'Authorization': `Bearer ${adminToken}` },
    body: form
  });
  let adminPhotoMeBody = null;
  try { adminPhotoMeBody = await adminPhotoMe.json(); } catch(e) {}
  console.log(`2C. PUT /api/v1/users/me/photo (Admin Token): Status ${adminPhotoMe.status}`);
  console.log(`    Body: ${JSON.stringify(adminPhotoMeBody)}`);

  // ==============================================================
  // TEST SECTION 3: INSTRUCTOR accessing Admin Service APIs
  // ==============================================================
  console.log('\n--- SECTION 3: INSTRUCTOR on Admin Service APIs (/api/v1/admin/me) ---');

  const instGetAdmin = await fetch(`${BASE_URL}/api/v1/admin/me`, {
    headers: { 'Authorization': `Bearer ${instructorToken}` }
  });
  let instGetAdminBody = null;
  try { instGetAdminBody = await instGetAdmin.json(); } catch(e) {}
  console.log(`3A. GET /api/v1/admin/me (Instructor Token): Status ${instGetAdmin.status}`);
  console.log(`    Body: ${JSON.stringify(instGetAdminBody)}`);

  // ==============================================================
  // TEST SECTION 4: UNAUTHENTICATED & INVALID JWT TESTS
  // ==============================================================
  console.log('\n--- SECTION 4: UNAUTHENTICATED & INVALID TOKEN TESTS ---');

  const noAuthUsers = await fetch(`${BASE_URL}/api/v1/users/me`);
  console.log(`4A. GET /api/v1/users/me (No Auth): Status ${noAuthUsers.status}`);

  const badAuthUsers = await fetch(`${BASE_URL}/api/v1/users/me`, {
    headers: { 'Authorization': 'Bearer invalid.fake.token' }
  });
  console.log(`4B. GET /api/v1/users/me (Bad Token): Status ${badAuthUsers.status}`);

  const noAuthAdmin = await fetch(`${BASE_URL}/api/v1/admin/me`);
  console.log(`4C. GET /api/v1/admin/me (No Auth): Status ${noAuthAdmin.status}`);

  const badAuthAdmin = await fetch(`${BASE_URL}/api/v1/admin/me`, {
    headers: { 'Authorization': 'Bearer invalid.fake.token' }
  });
  console.log(`4D. GET /api/v1/admin/me (Bad Token): Status ${badAuthAdmin.status}`);

  console.log('\n================================================================');
  console.log('                    AUDIT SUITE COMPLETE                        ');
  console.log('================================================================');
}

runAudit();

