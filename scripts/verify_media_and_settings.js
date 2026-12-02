const http = require('http');
const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

function request(url, options, body) {
  return new Promise((resolve, reject) => {
    const r = http.request(url, options, (res) => {
      let data = '';
      res.on('data', chunk => data += chunk);
      res.on('end', () => {
        let json = null;
        try { json = JSON.parse(data); } catch(e) {}
        resolve({ status: res.statusCode, headers: res.headers, raw: data, json });
      });
    });
    r.on('error', reject);
    if (body) {
      if (typeof body === 'object' && !Buffer.isBuffer(body) && !(typeof body === 'string')) {
        body = JSON.stringify(body);
      }
      r.write(body);
    }
    r.end();
  });
}

async function main() {
  console.log('=== ADMIN LOGIN ===');
  const loginRes = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' });

  console.log('Admin login status:', loginRes.status);
  const adminToken = loginRes.json?.authentication?.accessToken;
  if (!adminToken) {
    throw new Error('Admin login failed: ' + loginRes.raw);
  }
  console.log('Admin token acquired successfully.');

  console.log('\n=== TESTING ADMIN SETTINGS ENDPOINTS ===');
  
  // 1. GET platform settings
  console.log('1. GET /api/v1/admin/settings/platform');
  const getPlatRes = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });
  console.log('   Status:', getPlatRes.status);
  console.log('   Data:', getPlatRes.json);

  // 2. PUT platform settings
  console.log('\n2. PUT /api/v1/admin/settings/platform');
  const updatePlatPayload = {
    siteName: 'Asivo Learning Ecosystem - Production',
    tagline: 'High-Stakes Engineering & Distributed Systems Architecture',
    supportEmail: 'director@asivo.internal',
    maintenanceMode: false,
    maxUsers: 75000,
    allowRegistrations: true,
    sessionTimeout: 180
  };
  const putPlatRes = await request('http://localhost:8079/api/v1/admin/settings/platform', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, updatePlatPayload);
  console.log('   Status:', putPlatRes.status);
  console.log('   Updated Data:', putPlatRes.json);

  // 3. GET payment settings
  console.log('\n3. GET /api/v1/admin/settings/payment');
  const getPayRes = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });
  console.log('   Status:', getPayRes.status);
  console.log('   Data:', getPayRes.json);

  // 4. PUT payment settings
  console.log('\n4. PUT /api/v1/admin/settings/payment');
  const updatePayPayload = {
    paymentGateway: 'PayU',
    currency: 'INR',
    taxPercentage: 18,
    payoutSchedule: 'weekly'
  };
  const putPayRes = await request('http://localhost:8079/api/v1/admin/settings/payment', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, updatePayPayload);
  console.log('   Status:', putPayRes.status);
  console.log('   Updated Data:', putPayRes.json);

  // 5. GET notification settings
  console.log('\n5. GET /api/v1/admin/settings/notifications');
  const getNotifRes = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'GET',
    headers: { 'Authorization': `Bearer ${adminToken}` }
  });
  console.log('   Status:', getNotifRes.status);
  console.log('   Data:', getNotifRes.json);

  // 6. PUT notification settings
  console.log('\n6. PUT /api/v1/admin/settings/notifications');
  const updateNotifPayload = {
    emailEnabled: true,
    smsEnabled: false,
    pushNotifications: true,
    digestFrequency: 'daily'
  };
  const putNotifRes = await request('http://localhost:8079/api/v1/admin/settings/notifications', {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${adminToken}`
    }
  }, updateNotifPayload);
  console.log('   Status:', putNotifRes.status);
  console.log('   Updated Data:', putNotifRes.json);

  console.log('\n=== TESTING DURABLE MEDIA UPLOAD & PERSISTENCE ===');
  // Create a multipart form-data payload for /api/v1/admin/media/upload
  const boundary = '----WebKitFormBoundary' + Math.random().toString(36).substring(2);
  const testImageBuffer = Buffer.from('GIF89a\x01\x00\x01\x00\x80\x00\x00\xff\xff\xff\x00\x00\x00!\xf9\x04\x01\x00\x00\x00\x00,\x00\x00\x00\x00\x01\x00\x01\x00\x00\x02\x02D\x01\x00;'); // Valid 1x1 transparent GIF
  
  let multipartBody = Buffer.concat([
    Buffer.from(`--${boundary}\r\nContent-Disposition: form-data; name="file"; filename="persistence_test.gif"\r\nContent-Type: image/gif\r\n\r\n`),
    testImageBuffer,
    Buffer.from(`\r\n--${boundary}\r\nContent-Disposition: form-data; name="altText"\r\n\r\nPersistence Test Image\r\n--${boundary}--\r\n`)
  ]);

  const uploadRes = await request('http://localhost:8079/api/v1/admin/media/upload', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${adminToken}`,
      'Content-Type': `multipart/form-data; boundary=${boundary}`,
      'Content-Length': multipartBody.length
    }
  }, multipartBody);

  console.log('Upload status:', uploadRes.status);
  console.log('Upload response:', uploadRes.json);
  const fileUrl = uploadRes.json?.data?.fileUrl;
  const fileName = fileUrl?.split('/').pop();
  console.log('Uploaded File URL:', fileUrl);
  console.log('Uploaded File Name:', fileName);

  if (!fileName) {
    throw new Error('Upload did not return fileName: ' + uploadRes.raw);
  }

  // Verify access before restart
  console.log('\nVerifying media public access before restart...');
  const beforeRes = await request(`http://localhost:8079/api/v1/public/media/${fileName}`, {
    method: 'GET'
  });
  console.log('   Public GET status before restart:', beforeRes.status);

  // Check file exists on host disk
  const hostFilePath = path.join(__dirname, '..', 'uploads', 'cms', fileName);
  console.log('   Checking host file exists at:', hostFilePath);
  const hostExistsBefore = fs.existsSync(hostFilePath);
  console.log('   Host file exists before restart:', hostExistsBefore);

  // RECREATE admin-service container
  console.log('\n--- Recreating cyberlearnix-admin-service container ---');
  execSync('docker compose -p lms -f docker/compose.yml up -d --force-recreate --no-deps admin-service', {
    cwd: path.join(__dirname, '..'),
    stdio: 'inherit'
  });

  console.log('Waiting 15s for admin-service to restart...');
  await new Promise(r => setTimeout(r, 15000));

  // Verify access AFTER restart
  console.log('\nVerifying media public access AFTER container recreation...');
  const afterRes = await request(`http://localhost:8079/api/v1/public/media/${fileName}`, {
    method: 'GET'
  });
  console.log('   Public GET status after restart:', afterRes.status);

  const hostExistsAfter = fs.existsSync(hostFilePath);
  console.log('   Host file exists after restart:', hostExistsAfter);

  if (afterRes.status === 200 && hostExistsAfter) {
    console.log('\n>>> SUCCESS: DURABLE MEDIA PERSISTENCE VERIFIED! <<<');
  } else {
    console.log('\n>>> FAILURE: File was not preserved across container recreation! <<<');
  }
}

main().catch(err => {
  console.error('Test execution error:', err);
  process.exit(1);
});
