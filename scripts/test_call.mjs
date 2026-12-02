import crypto from 'crypto';
import http from 'http';

function b64url(obj) {
  return Buffer.from(JSON.stringify(obj)).toString('base64url');
}

const h = b64url({ alg: 'HS256', typ: 'JWT' });
const now = Math.floor(Date.now() / 1000);
const p = b64url({
  sub: '1d719939-6607-539c-bb4f-4b9e08cbbe53',
  userId: '1d719939-6607-539c-bb4f-4b9e08cbbe53',
  email: 'student08@cyberlearnix.test',
  role: 'STUDENT',
  type: 'access',
  iss: 'cyberlearnix',
  aud: 'cyberlearnix-clients',
  iat: now,
  exp: now + 3600,
});
const sig = crypto
  .createHmac('sha256', '8c4e9d2f1a7b6c5d9e3f0a1b7c8d4e5f9a2b6c1d8e7f3a4b5c9d1e6f8a2b7c3')
  .update(h + '.' + p)
  .digest('base64url');

const token = h + '.' + p + '.' + sig;

const req = http.request(
  {
    hostname: 'localhost',
    port: 8079,
    path: '/api/v1/ai/learning/summary?courseId=300',
    method: 'GET',
    headers: {
      Authorization: `Bearer ${token}`,
    },
  },
  (res) => {
    let data = '';
    res.on('data', (c) => (data += c));
    res.on('end', () => {
      console.log('Status:', res.statusCode);
      console.log('Response:', data);
    });
  }
);
req.end();

