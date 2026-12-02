const http = require('http');
const { execSync } = require('child_process');

function post(url, data, token) {
  return new Promise((resolve) => {
    const u = new URL(url);
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers['Authorization'] = 'Bearer ' + token;
    const bodyStr = JSON.stringify(data);
    const req = http.request(url, { method: 'POST', headers }, res => {
      let d = '';
      res.on('data', c => d += c);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, data: JSON.parse(d || '{}'), raw: d });
        } catch {
          resolve({ status: res.statusCode, raw: d });
        }
      });
    });
    req.write(bodyStr);
    req.end();
  });
}

function get(url, token) {
  return new Promise((resolve) => {
    const headers = {};
    if (token) headers['Authorization'] = 'Bearer ' + token;
    http.get(url, { headers }, res => {
      let d = '';
      res.on('data', c => d += c);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, data: JSON.parse(d || '{}'), raw: d });
        } catch {
          resolve({ status: res.statusCode, raw: d });
        }
      });
    });
  });
}

async function run() {
  console.log('Logging in as Admin...');
  const adminLogin = await post('http://localhost:8079/api/v1/auth/login', {
    email: 'dev.cyberlearnix@gmail.com',
    password: 'MainAdmin@123'
  });
  const adminId = adminLogin.data.user.id;
  console.log('Admin ID:', adminId);

  // Student A
  const ts = Date.now();
  const emailA = `student_a_${ts}@cyberlearnix.test`;
  await post('http://localhost:8079/api/v1/auth/register', {
    email: emailA,
    password: 'Password@123',
    firstName: 'StudentA',
    lastName: 'SecurityTest',
    role: 'STUDENT'
  });
  const otpA = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_user_db -t -c "SELECT otp_code FROM email_otps WHERE email='${emailA}' ORDER BY created_at DESC LIMIT 1;"`).toString().trim();
  await post('http://localhost:8079/api/v1/auth/verify-email', { email: emailA, otp: otpA });
  const loginA = await post('http://localhost:8079/api/v1/auth/login', { email: emailA, password: 'Password@123' });
  const tokenA = loginA.data.authentication.accessToken;
  const idA = loginA.data.user.id;
  console.log('Student A created:', idA);

  // Student B
  const emailB = `student_b_${ts}@cyberlearnix.test`;
  await post('http://localhost:8079/api/v1/auth/register', {
    email: emailB,
    password: 'Password@123',
    firstName: 'StudentB',
    lastName: 'SecurityTest',
    role: 'STUDENT'
  });
  const otpB = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_user_db -t -c "SELECT otp_code FROM email_otps WHERE email='${emailB}' ORDER BY created_at DESC LIMIT 1;"`).toString().trim();
  await post('http://localhost:8079/api/v1/auth/verify-email', { email: emailB, otp: otpB });
  const loginB = await post('http://localhost:8079/api/v1/auth/login', { email: emailB, password: 'Password@123' });
  const tokenB = loginB.data.authentication.accessToken;
  const idB = loginB.data.user.id;
  console.log('Student B created:', idB);

  // Test 1: Student A reading Student B's profile via GET /api/v1/users/{idB}
  const test1 = await get(`http://localhost:8079/api/v1/users/${idB}`, tokenA);
  console.log('Test 1 (Student A reading Student B profile): Status =', test1.status, 'Data =', test1.data);

  // Test 2: Student A reading Student B's notifications
  // Let's create a notification for Student B
  const notifResp = await post('http://localhost:8079/api/v1/notifications', {
    userId: idB,
    title: 'Private Notice for Student B',
    message: 'Secret message for Student B',
    type: 'SYSTEM',
    priority: 'HIGH'
  }, adminLogin.data.authentication.accessToken);
  console.log('Created notif for B:', notifResp.status, notifResp.data);

  // Student A tries to read Student B's notification feed
  const test2 = await get(`http://localhost:8079/api/v1/notifications/user/${idB}`, tokenA);
  console.log('Test 2 (Student A reading Student B notifications): Status =', test2.status, 'Data =', test2.data);

  // Test 3: Student A reading Student B's orders
  // Let's see what order endpoint exists: /api/v1/orders/{orderId} or /api/v1/orders/user/{userId}
  const test3 = await get(`http://localhost:8079/api/v1/orders/user/${idB}`, tokenA);
  console.log('Test 3 (Student A reading Student B orders): Status =', test3.status, 'Data =', test3.data);

  // Test 4: Student A accessing admin mutations
  const test4 = await post('http://localhost:8079/api/v1/banners', {
    title: 'Malicious Banner',
    imageUrl: 'http://evil.com/img.png'
  }, tokenA);
  console.log('Test 4 (Student A accessing Admin Banner creation): Status =', test4.status);
}

run().catch(console.error);

