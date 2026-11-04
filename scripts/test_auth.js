const http = require('http');

function postJson(urlStr, data, headers = {}) {
  return new Promise((resolve, reject) => {
    const url = new URL(urlStr);
    const bodyStr = JSON.stringify(data);
    const req = http.request({
      hostname: url.hostname,
      port: url.port,
      path: url.pathname + url.search,
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Content-Length': Buffer.byteLength(bodyStr),
        ...headers
      }
    }, res => {
      let body = '';
      res.on('data', chunk => body += chunk);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, headers: res.headers, data: JSON.parse(body) });
        } catch(e) {
          resolve({ status: res.statusCode, headers: res.headers, raw: body });
        }
      });
    });
    req.on('error', reject);
    req.write(bodyStr);
    req.end();
  });
}

function getJson(urlStr, headers = {}) {
  return new Promise((resolve, reject) => {
    const url = new URL(urlStr);
    const req = http.request({
      hostname: url.hostname,
      port: url.port,
      path: url.pathname + url.search,
      method: 'GET',
      headers: {
        ...headers
      }
    }, res => {
      let body = '';
      res.on('data', chunk => body += chunk);
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, headers: res.headers, data: JSON.parse(body) });
        } catch(e) {
          resolve({ status: res.statusCode, headers: res.headers, raw: body });
        }
      });
    });
    req.on('error', reject);
    req.end();
  });
}

async function run() {
  console.log('Testing Admin login on http://localhost:8079/api/v1/admin/login...');
  try {
    const res = await postJson('http://localhost:8079/api/v1/admin/login', {
      email: 'dev.cyberlearnix@gmail.com',
      password: 'MainAdmin@123'
    });
    console.log('Admin login status:', res.status);
    console.log('Response keys:', Object.keys(res.data || {}));
    if (res.data && res.data.data) {
      console.log('Data keys:', Object.keys(res.data.data));
      if (res.data.data.accessToken) {
        console.log('Got accessToken (length ' + res.data.data.accessToken.length + ')');
        
        // Test calling /api/v1/admin/users
        console.log('\nTesting GET /api/v1/admin/users with token...');
        const userRes = await getJson('http://localhost:8079/api/v1/admin/users', {
          'Authorization': 'Bearer ' + res.data.data.accessToken
        });
        console.log('Users status:', userRes.status);
        console.log('Users response sample:', JSON.stringify(userRes.data || userRes.raw).substring(0, 200));
      }
    }
  } catch(err) {
    console.error('Login error:', err.message);
  }
}

run();

