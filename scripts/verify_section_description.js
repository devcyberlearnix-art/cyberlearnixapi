const http = require('http');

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
      if (typeof body === 'object') body = JSON.stringify(body);
      r.write(body);
    }
    r.end();
  });
}

async function main() {
  console.log('1. Logging in as instructor...');
  const loginRes = await request('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' }
  }, { email: 'instructor04@cyberlearnix.test', password: 'Password@123' });

  console.log('   Login Status:', loginRes.status);
  const token = loginRes.json?.authentication?.accessToken;
  if (!token) throw new Error('Failed to get token: ' + loginRes.raw);

  console.log('2. Creating Course...');
  const courseRes = await request('http://localhost:8079/api/v1/courses', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer ' + token
    }
  }, {
    title: 'Persistence Verification ' + Date.now(),
    description: 'Testing section description persistence in PostgreSQL',
    category: 'Software Engineering',
    level: 'BEGINNER',
    price: 0,
    instructorId: '4ed98d5a-847e-5d3c-a092-2e19967a45e0'
  });

  console.log('   Course Status:', courseRes.status);
  console.log('   Course Response:', courseRes.raw);
  const courseId = courseRes.json?.data?.id || courseRes.json?.id;
  console.log('   Course ID:', courseId);

  console.log('3. Adding Section WITH description...');
  const sectionRes = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': 'Bearer ' + token
    }
  }, {
    title: 'Section 1 - Architecture Foundations',
    orderIndex: 1,
    description: 'Deep dive into distributed systems persistence, WAL, and MVCC.'
  });

  console.log('   Section Status:', sectionRes.status);
  console.log('   Section Response:', JSON.stringify(sectionRes.json, null, 2));

  console.log('4. Fetching Course Sections from GET endpoint...');
  const getSectionsRes = await request(`http://localhost:8079/api/v1/courses/${courseId}/sections`, {
    method: 'GET',
    headers: {
      'Authorization': 'Bearer ' + token
    }
  });

  console.log('   Get Sections Status:', getSectionsRes.status);
  console.log('   Sections:', JSON.stringify(getSectionsRes.json, null, 2));
}

main().catch(console.error);
