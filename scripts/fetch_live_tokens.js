const http = require('http');

function postJson(urlStr, data) {
  return new Promise((resolve) => {
    const url = new URL(urlStr);
    const bodyStr = JSON.stringify(data);
    const req = http.request({
      hostname: url.hostname,
      port: url.port,
      path: url.pathname,
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(bodyStr)
      }
    }, res => {
      let body = '';
      res.on('data', chunk => body += chunk);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, data: JSON.parse(body) });
        } catch(e) {
          resolve({ status: res.statusCode, raw: body });
        }
      });
    });
    req.on('error', err => resolve({ status: 0, error: err.message }));
    req.write(bodyStr);
    req.end();
  });
}

async function getTokens() {
  console.log('Fetching live tokens...');

  // 1. Admin
  const adminRes = await postJson('http://localhost:8079/api/v1/admin/login', {
    email: 'dev.cyberlearnix@gmail.com',
    password: 'MainAdmin@123'
  });
  const adminToken = adminRes.data?.authentication?.accessToken || '';
  const adminRefresh = adminRes.data?.authentication?.refreshToken || '';
  console.log('Admin Token:', adminToken ? 'Retrieved (' + adminToken.length + ' chars)' : 'Failed');

  // 2. Student
  const studentRes = await postJson('http://localhost:8079/api/v1/auth/login', {
    email: 'audit_1793817165209@cyberlearnix.test',
    password: 'Password@123'
  });
  const studentToken = studentRes.data?.authentication?.accessToken || '';
  const studentRefresh = studentRes.data?.authentication?.refreshToken || '';
  console.log('Student Token:', studentToken ? 'Retrieved (' + studentToken.length + ' chars)' : 'Failed');

  return {
    adminToken,
    adminRefresh,
    studentToken,
    studentRefresh
  };
}

getTokens();

