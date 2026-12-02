const fs = require('fs');

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function runTests() {
  const results = [];
  const log = (name, passed, details = '') => {
    results.push({ name, passed, details });
    console.log(`${passed ? '✅ PASS' : '❌ FAIL'}: ${name}${details ? ' - ' + details : ''}`);
  };

  const BASE_URL = 'http://localhost:8079';

  // 1x1 dummy PNG image buffer
  const dummyPng = Buffer.from(
    'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==',
    'base64'
  );

  console.log('\n======================================================');
  console.log('       ADMIN PROFILE API VERIFICATION SUITE           ');
  console.log('======================================================\n');

  // STEP 1: Admin Login
  let adminToken = null;
  let adminId = null;
  try {
    const loginRes = await fetch(`${BASE_URL}/api/v1/admin/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        email: 'dev.cyberlearnix@gmail.com',
        password: 'MainAdmin@123'
      })
    });
    const loginData = await loginRes.json();
    if (loginRes.ok && (loginData.authentication?.accessToken || loginData.data?.token)) {
      adminToken = loginData.authentication?.accessToken || loginData.data?.token;
      adminId = loginData.admin?.id || loginData.data?.admin?.id;
      log('Admin Login (POST /api/v1/admin/login)', true, `Admin ID: ${adminId}`);
    } else {
      log('Admin Login (POST /api/v1/admin/login)', false, JSON.stringify(loginData));
    }
  } catch (err) {
    log('Admin Login (POST /api/v1/admin/login)', false, err.message);
  }

  await sleep(400);

  if (adminToken) {
    const adminHeaders = {
      'Authorization': `Bearer ${adminToken}`
    };

    // STEP 2: Admin Get Profile
    try {
      const getRes = await fetch(`${BASE_URL}/api/v1/admin/me`, { headers: adminHeaders });
      const getData = await getRes.json();
      const admin = getData?.data?.admin || getData?.admin;
      if (getRes.ok && admin) {
        log('Admin Get Profile (GET /api/v1/admin/me)', true, `Email: ${admin.email}, Role: ${admin.role}`);
      } else {
        log('Admin Get Profile (GET /api/v1/admin/me)', false, JSON.stringify(getData));
      }
    } catch (err) {
      log('Admin Get Profile (GET /api/v1/admin/me)', false, err.message);
    }

    await sleep(400);

    // STEP 3: Admin Update Profile Info
    const updatePayload = {
      firstName: 'DevAdmin',
      lastName: 'Lead',
      mobileNumber: '+919876543210',
      city: 'Hyderabad',
      state: 'Telangana',
      country: 'India',
      preferredLanguage: 'EN'
    };
    try {
      const putRes = await fetch(`${BASE_URL}/api/v1/admin/me`, {
        method: 'PUT',
        headers: { ...adminHeaders, 'Content-Type': 'application/json' },
        body: JSON.stringify(updatePayload)
      });
      const putData = await putRes.json();
      const updated = putData?.data?.admin || putData?.admin;
      if (putRes.ok && updated?.firstName === 'DevAdmin' && updated?.mobileNumber === '+919876543210') {
        log('Admin Update Profile (PUT /api/v1/admin/me)', true, `Updated Name: ${updated.firstName} ${updated.lastName}`);
      } else {
        log('Admin Update Profile (PUT /api/v1/admin/me)', false, JSON.stringify(putData));
      }
    } catch (err) {
      log('Admin Update Profile (PUT /api/v1/admin/me)', false, err.message);
    }

    await sleep(400);

    // STEP 4: Admin Upload Profile Photo
    let uploadedAdminPhotoUrl = null;
    try {
      const form = new FormData();
      form.append('photo', new Blob([dummyPng], { type: 'image/png' }), 'admin_avatar.png');
      const photoRes = await fetch(`${BASE_URL}/api/v1/admin/me/photo`, {
        method: 'POST',
        headers: adminHeaders,
        body: form
      });
      const photoData = await photoRes.json();
      const admin = photoData?.data?.admin || photoData?.admin;
      if (photoRes.ok && admin?.profilePhoto) {
        uploadedAdminPhotoUrl = admin.profilePhoto;
        log('Admin Upload Profile Photo (POST /api/v1/admin/me/photo)', true, `URL: ${admin.profilePhoto}`);
      } else {
        log('Admin Upload Profile Photo (POST /api/v1/admin/me/photo)', false, JSON.stringify(photoData));
      }
    } catch (err) {
      log('Admin Upload Profile Photo (POST /api/v1/admin/me/photo)', false, err.message);
    }

    await sleep(400);

    // STEP 5: Admin Upload Cover Photo
    let uploadedAdminCoverUrl = null;
    try {
      const form = new FormData();
      form.append('coverPhoto', new Blob([dummyPng], { type: 'image/png' }), 'admin_cover.png');
      const coverRes = await fetch(`${BASE_URL}/api/v1/admin/me/cover-photo`, {
        method: 'POST',
        headers: adminHeaders,
        body: form
      });
      const coverData = await coverRes.json();
      const admin = coverData?.data?.admin || coverData?.admin;
      if (coverRes.ok && admin?.coverPhoto) {
        uploadedAdminCoverUrl = admin.coverPhoto;
        log('Admin Upload Cover Photo (POST /api/v1/admin/me/cover-photo)', true, `URL: ${admin.coverPhoto}`);
      } else {
        log('Admin Upload Cover Photo (POST /api/v1/admin/me/cover-photo)', false, JSON.stringify(coverData));
      }
    } catch (err) {
      log('Admin Upload Cover Photo (POST /api/v1/admin/me/cover-photo)', false, err.message);
    }

    await sleep(400);

    // STEP 6: Admin Profile Persistence Verification (Fresh GET)
    try {
      const verifyRes = await fetch(`${BASE_URL}/api/v1/admin/me`, { headers: adminHeaders });
      const verifyData = await verifyRes.json();
      const admin = verifyData?.data?.admin || verifyData?.admin;
      const persists = admin?.firstName === 'DevAdmin' &&
                       admin?.profilePhoto === uploadedAdminPhotoUrl &&
                       admin?.coverPhoto === uploadedAdminCoverUrl &&
                       admin?.mobileNumber === '+919876543210';
      log('Admin Persistence Verification (GET /api/v1/admin/me)', persists,
        `photo: ${admin?.profilePhoto ? 'MATCH' : 'MISSING'}, cover: ${admin?.coverPhoto ? 'MATCH' : 'MISSING'}`);
    } catch (err) {
      log('Admin Persistence Verification (GET /api/v1/admin/me)', false, err.message);
    }

    await sleep(400);

    // STEP 7: Admin Delete Profile Photo
    try {
      const delRes = await fetch(`${BASE_URL}/api/v1/admin/me/photo`, {
        method: 'DELETE',
        headers: adminHeaders
      });
      const delData = await delRes.json();
      const admin = delData?.data?.admin || delData?.admin;
      log('Admin Delete Profile Photo (DELETE /api/v1/admin/me/photo)', delRes.ok && !admin?.profilePhoto, `photo: ${admin?.profilePhoto}`);
    } catch (err) {
      log('Admin Delete Profile Photo (DELETE /api/v1/admin/me/photo)', false, err.message);
    }

    await sleep(400);

    // STEP 8: Admin Delete Cover Photo
    try {
      const delRes = await fetch(`${BASE_URL}/api/v1/admin/me/cover-photo`, {
        method: 'DELETE',
        headers: adminHeaders
      });
      const delData = await delRes.json();
      const admin = delData?.data?.admin || delData?.admin;
      log('Admin Delete Cover Photo (DELETE /api/v1/admin/me/cover-photo)', delRes.ok && !admin?.coverPhoto, `cover: ${admin?.coverPhoto}`);
    } catch (err) {
      log('Admin Delete Cover Photo (DELETE /api/v1/admin/me/cover-photo)', false, err.message);
    }

    await sleep(400);

    // STEP 9: Negative Test: Reject Non-Image File
    try {
      const form = new FormData();
      form.append('photo', new Blob(['fake text content'], { type: 'text/plain' }), 'malicious.txt');
      const badRes = await fetch(`${BASE_URL}/api/v1/admin/me/photo`, {
        method: 'POST',
        headers: adminHeaders,
        body: form
      });
      log('Admin Negative Test: Reject Non-Image File (POST /api/v1/admin/me/photo)', badRes.status === 400, `Status: ${badRes.status}`);
    } catch (err) {
      log('Admin Negative Test: Reject Non-Image File', false, err.message);
    }
  }

  console.log('\n======================================================');
  console.log('     INSTRUCTOR PROFILE API VERIFICATION SUITE         ');
  console.log('======================================================\n');

  // STEP 10: Instructor Login
  let instructorToken = null;
  let instructorUserId = null;
  try {
    const instLoginRes = await fetch(`${BASE_URL}/api/v1/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        email: 'v27_applicant_1793621752200@cyberlearnix.com',
        password: 'Password@123'
      })
    });
    const instLoginData = await instLoginRes.json();
    if (instLoginRes.ok && (instLoginData.authentication?.accessToken || instLoginData.accessToken)) {
      instructorToken = instLoginData.authentication?.accessToken || instLoginData.accessToken;
      instructorUserId = instLoginData.user?.id || instLoginData.userId;
      log('Instructor Login (POST /api/v1/auth/login)', true, `Instructor ID: ${instructorUserId}`);
    } else {
      log('Instructor Login (POST /api/v1/auth/login)', false, JSON.stringify(instLoginData));
    }
  } catch (err) {
    log('Instructor Login (POST /api/v1/auth/login)', false, err.message);
  }

  await sleep(400);

  if (instructorToken) {
    const instHeaders = {
      'Authorization': `Bearer ${instructorToken}`
    };

    // STEP 11: Instructor Get Profile (GET /api/v1/users/me)
    try {
      const getRes = await fetch(`${BASE_URL}/api/v1/users/me`, { headers: instHeaders });
      const getData = await getRes.json();
      const profile = getData?.data || getData;
      log('Instructor Get Profile (GET /api/v1/users/me)', getRes.ok && profile?.email, `Email: ${profile?.email}, Role: ${profile?.role || profile?.userRole}`);
    } catch (err) {
      log('Instructor Get Profile (GET /api/v1/users/me)', false, err.message);
    }

    await sleep(400);

    // STEP 12: Instructor Get Profile Alias (GET /api/v1/instructors/profile)
    try {
      const getAliasRes = await fetch(`${BASE_URL}/api/v1/instructors/profile`, { headers: instHeaders });
      const getAliasData = await getAliasRes.json();
      const profile = getAliasData?.data || getAliasData;
      log('Instructor Get Profile Alias (GET /api/v1/instructors/profile)', getAliasRes.ok && profile?.email, `Email: ${profile?.email}`);
    } catch (err) {
      log('Instructor Get Profile Alias (GET /api/v1/instructors/profile)', false, err.message);
    }

    await sleep(400);

    // STEP 13: Instructor Update Profile (PUT /api/v1/users/me)
    try {
      const updatePayload = {
        firstName: 'Elena',
        lastName: 'Rostova',
        mobile: '+919988776655',
        city: 'Bangalore',
        state: 'Karnataka',
        country: 'India',
        preferredLanguage: 'EN',
        skills: 'System Design, Microservices, Spring Boot, React'
      };
      const putRes = await fetch(`${BASE_URL}/api/v1/users/me`, {
        method: 'PUT',
        headers: { ...instHeaders, 'Content-Type': 'application/json' },
        body: JSON.stringify(updatePayload)
      });
      const putData = await putRes.json();
      const profile = putData?.data || putData;
      log('Instructor Update Profile (PUT /api/v1/users/me)', putRes.ok && profile?.firstName === 'Elena', `Name: ${profile?.firstName} ${profile?.lastName}`);
    } catch (err) {
      log('Instructor Update Profile (PUT /api/v1/users/me)', false, err.message);
    }

    await sleep(400);

    // STEP 14: Instructor Upload Profile Photo (PUT /api/v1/users/me/photo)
    let uploadedInstPhotoUrl = null;
    try {
      const form = new FormData();
      form.append('file', new Blob([dummyPng], { type: 'image/png' }), 'inst_photo.png');
      const photoRes = await fetch(`${BASE_URL}/api/v1/users/me/photo`, {
        method: 'PUT',
        headers: instHeaders,
        body: form
      });
      const photoData = await photoRes.json();
      const profile = photoData?.data || photoData;
      if (photoRes.ok && profile?.profilePhoto) {
        uploadedInstPhotoUrl = profile.profilePhoto;
        log('Instructor Upload Profile Photo (PUT /api/v1/users/me/photo)', true, `URL: ${profile.profilePhoto}`);
      } else {
        log('Instructor Upload Profile Photo (PUT /api/v1/users/me/photo)', false, JSON.stringify(photoData));
      }
    } catch (err) {
      log('Instructor Upload Profile Photo (PUT /api/v1/users/me/photo)', false, err.message);
    }

    await sleep(400);

    // STEP 15: Instructor Upload Cover Photo (PUT /api/v1/users/me/cover-photo)
    let uploadedInstCoverUrl = null;
    try {
      const form = new FormData();
      form.append('file', new Blob([dummyPng], { type: 'image/png' }), 'inst_cover.png');
      const coverRes = await fetch(`${BASE_URL}/api/v1/users/me/cover-photo`, {
        method: 'PUT',
        headers: instHeaders,
        body: form
      });
      const coverData = await coverRes.json();
      const profile = coverData?.data || coverData;
      if (coverRes.ok && profile?.coverPhoto) {
        uploadedInstCoverUrl = profile.coverPhoto;
        log('Instructor Upload Cover Photo (PUT /api/v1/users/me/cover-photo)', true, `URL: ${profile.coverPhoto}`);
      } else {
        log('Instructor Upload Cover Photo (PUT /api/v1/users/me/cover-photo)', false, JSON.stringify(coverData));
      }
    } catch (err) {
      log('Instructor Upload Cover Photo (PUT /api/v1/users/me/cover-photo)', false, err.message);
    }

    await sleep(400);

    // STEP 16: Instructor Persistence Verification (Fresh GET)
    try {
      const verifyRes = await fetch(`${BASE_URL}/api/v1/users/me`, { headers: instHeaders });
      const verifyData = await verifyRes.json();
      const profile = verifyData?.data || verifyData;
      const persists = profile?.firstName === 'Elena' &&
                       profile?.profilePhoto === uploadedInstPhotoUrl &&
                       profile?.coverPhoto === uploadedInstCoverUrl;
      log('Instructor Persistence Verification (GET /api/v1/users/me)', persists,
        `photo: ${profile?.profilePhoto ? 'MATCH' : 'MISSING'}, cover: ${profile?.coverPhoto ? 'MATCH' : 'MISSING'}`);
    } catch (err) {
      log('Instructor Persistence Verification (GET /api/v1/users/me)', false, err.message);
    }

    await sleep(400);

    // STEP 17: Instructor Delete Profile Photo & Cover Photo
    try {
      const delPhotoRes = await fetch(`${BASE_URL}/api/v1/users/me/photo`, {
        method: 'DELETE',
        headers: instHeaders
      });
      const delCoverRes = await fetch(`${BASE_URL}/api/v1/users/me/cover-photo`, {
        method: 'DELETE',
        headers: instHeaders
      });
      log('Instructor Remove Profile Photo (DELETE /api/v1/users/me/photo)', delPhotoRes.ok);
      log('Instructor Remove Cover Photo (DELETE /api/v1/users/me/cover-photo)', delCoverRes.ok);
    } catch (err) {
      log('Instructor Delete Photos', false, err.message);
    }

    await sleep(400);

    // STEP 18: Negative Test: Missing Auth Token
    try {
      const noAuthRes = await fetch(`${BASE_URL}/api/v1/users/me`);
      log('Instructor Negative Test: Missing Token Rejected (GET /api/v1/users/me)', noAuthRes.status === 401, `Status: ${noAuthRes.status}`);
    } catch (err) {
      log('Instructor Negative Test: Missing Token', false, err.message);
    }
  }

  console.log('\n======================================================');
  console.log(`SUMMARY: ${results.filter(r => r.passed).length} / ${results.length} TESTS PASSED`);
  console.log('======================================================\n');
}

runTests();
