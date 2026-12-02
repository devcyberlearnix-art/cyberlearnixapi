const http = require('http');
const crypto = require('crypto');

const GATEWAY_HOST = 'localhost';
const GATEWAY_PORT = 8080;
const JWT_SECRET = '8c4e9d2f1a7b6c5d9e3f0a1b7c8d4e5f9a2b6c1d8e7f3a4b5c9d1e6f8a2b7c3';

function b64url(obj) {
  return Buffer.from(JSON.stringify(obj)).toString('base64url');
}

function generateJwt(studentUuid, email) {
  const h = b64url({ alg: 'HS256', typ: 'JWT' });
  const now = Math.floor(Date.now() / 1000);
  const p = b64url({
    sub: studentUuid,
    userId: studentUuid,
    email: email,
    role: 'STUDENT',
    type: 'access',
    iss: 'cyberlearnix',
    aud: 'cyberlearnix-clients',
    iat: now,
    exp: now + 3600,
  });
  const sig = crypto.createHmac('sha256', JWT_SECRET).update(h + '.' + p).digest('base64url');
  return h + '.' + p + '.' + sig;
}

const STUDENT08_TOKEN = generateJwt('1d719939-6607-539c-bb4f-4b9e08cbbe53', 'student08@cyberlearnix.test');
const STUDENT05_TOKEN = generateJwt('979598d0-3b42-5c63-988f-a9178d243cb6', 'student05@cyberlearnix.test');

function requestJson(method, path, body, token) {
  return new Promise((resolve, reject) => {
    const payload = body ? JSON.stringify(body) : null;
    const req = http.request(
      {
        hostname: GATEWAY_HOST,
        port: GATEWAY_PORT,
        path,
        method,
        headers: {
          ...(payload ? { 'Content-Type': 'application/json', 'Content-Length': Buffer.byteLength(payload) } : {}),
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
      },
      (res) => {
        let raw = '';
        res.on('data', (c) => (raw += c));
        res.on('end', () => {
          let parsed;
          try {
            parsed = JSON.parse(raw);
          } catch {
            parsed = { raw };
          }
          resolve({ status: res.statusCode, headers: res.headers, data: parsed });
        });
      }
    );
    req.on('error', reject);
    if (payload) req.write(payload);
    req.end();
  });
}

function testSseStream(path, body, token) {
  return new Promise((resolve, reject) => {
    const payload = JSON.stringify(body);
    const req = http.request(
      {
        hostname: GATEWAY_HOST,
        port: GATEWAY_PORT,
        path,
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Content-Length': Buffer.byteLength(payload),
          Accept: 'text/event-stream',
          ...(token ? { Authorization: `Bearer ${token}` } : {}),
        },
      },
      (res) => {
        const events = [];
        let raw = '';
        res.on('data', (c) => {
          raw += c;
          const chunkStr = c.toString('utf8');
          if (chunkStr.includes('event:')) {
            events.push(chunkStr);
          }
        });
        res.on('end', () => {
          resolve({
            status: res.statusCode,
            contentType: res.headers['content-type'],
            eventCount: events.length,
            rawLength: raw.length,
            rawPreview: raw.slice(0, 200),
          });
        });
      }
    );
    req.on('error', reject);
    req.write(payload);
    req.end();
  });
}

async function runVerification() {
  console.log('================================================================');
  console.log('A & C. BACKEND & MICROSERVICE INTEGRATION VERIFICATION');
  console.log('================================================================\n');

  const report = [];

  // 1. Authentication & Security Boundaries
  console.log('>>> [1/7] Testing Authentication & Authorization Boundaries...');
  // 1a: Unauthenticated call to protected AI endpoint
  const noAuth = await requestJson('GET', '/api/v1/ai/conversations', null, null);
  const pass1a = noAuth.status === 401;
  console.log(`  [1a] Unauthenticated request -> HTTP ${noAuth.status} (Expected 401): ${pass1a ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'auth-unauthenticated-401', status: pass1a ? 'PASS' : 'FAIL', code: noAuth.status });

  // 1b: Valid Authenticated call
  const validAuth = await requestJson('GET', '/api/v1/ai/conversations', null, STUDENT08_TOKEN);
  const pass1b = validAuth.status === 200;
  console.log(`  [1b] Valid JWT student request -> HTTP ${validAuth.status} (Expected 200): ${pass1b ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'auth-valid-jwt-200', status: pass1b ? 'PASS' : 'FAIL', code: validAuth.status });

  // 1c: Unenrolled student access to Course 300
  const unenroll = await requestJson('POST', '/api/v1/ai/conversations', { courseId: 300, title: 'Unenrolled' }, STUDENT05_TOKEN);
  const pass1c = unenroll.status === 403;
  console.log(`  [1c] Unenrolled student Course 300 boundary -> HTTP ${unenroll.status} (Expected 403): ${pass1c ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'authz-unenrolled-boundary-403', status: pass1c ? 'PASS' : 'FAIL', code: unenroll.status });

  // 2. Anti-IDOR & Conversation Ownership
  console.log('\n>>> [2/7] Testing Conversation Ownership & Anti-IDOR Defense...');
  // Student 08 creates conversation
  const createConv = await requestJson('POST', '/api/v1/ai/conversations', { courseId: 300, title: 'Ownership Test Session' }, STUDENT08_TOKEN);
  const convId = createConv.data?.conversationId;
  console.log(`  Created Conversation ID: ${convId}`);

  // Student 08 fetches their own conversation
  const ownerFetch = await requestJson('GET', `/api/v1/ai/conversations/${convId}`, null, STUDENT08_TOKEN);
  const pass2a = ownerFetch.status === 200;
  console.log(`  [2a] Owner accesses conversation -> HTTP ${ownerFetch.status} (Expected 200): ${pass2a ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'idor-owner-access-200', status: pass2a ? 'PASS' : 'FAIL', code: ownerFetch.status });

  // Student 05 tries to fetch Student 08's conversation (IDOR Attack Probe)
  const idorProbe = await requestJson('GET', `/api/v1/ai/conversations/${convId}`, null, STUDENT05_TOKEN);
  const pass2b = idorProbe.status === 404 || idorProbe.status === 403;
  console.log(`  [2b] Cross-student IDOR probe -> HTTP ${idorProbe.status} (Expected 404/403): ${pass2b ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'idor-cross-student-blocked', status: pass2b ? 'PASS' : 'FAIL', code: idorProbe.status });

  // 3. Error Handling & Validation
  console.log('\n>>> [3/7] Testing Input Validation & Error Handling...');
  // Missing required conversationId in chat
  const missingConvId = await requestJson('POST', '/api/v1/ai/chat', { message: 'Hello' }, STUDENT08_TOKEN);
  const pass3a = missingConvId.status === 400;
  console.log(`  [3a] Missing required conversationId -> HTTP ${missingConvId.status} (Expected 400): ${pass3a ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'validation-missing-field-400', status: pass3a ? 'PASS' : 'FAIL', code: missingConvId.status });

  // Blank message
  const blankMsg = await requestJson('POST', '/api/v1/ai/chat', { conversationId: convId, message: '' }, STUDENT08_TOKEN);
  const pass3b = blankMsg.status === 400;
  console.log(`  [3b] Blank message content -> HTTP ${blankMsg.status} (Expected 400): ${pass3b ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'validation-blank-message-400', status: pass3b ? 'PASS' : 'FAIL', code: blankMsg.status });

  // 4. Downstream LMS Integration
  console.log('\n>>> [4/7] Testing Downstream LMS Service Integration (Course, Progress, Assignment, User)...');
  // 4a: Learning summary (calls downstream course-service progress API)
  const summaryRes = await requestJson('GET', '/api/v1/ai/learning/summary?courseId=300', null, STUDENT08_TOKEN);
  const pass4a = summaryRes.status === 200 && summaryRes.data?.courseTitle && summaryRes.data?.totalLectures === 58;
  console.log(`  [4a] Learning Summary -> HTTP ${summaryRes.status}, Total Lectures: ${summaryRes.data?.totalLectures}, Course: ${summaryRes.data?.courseTitle}: ${pass4a ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'downstream-learning-summary-integration', status: pass4a ? 'PASS' : 'FAIL', code: summaryRes.status });

  // 4b: Course Context resolution (calls course-service curriculum API)
  const contextRes = await requestJson('POST', '/api/v1/ai/context/resolve', { courseId: 300, pageType: 'COURSE' }, STUDENT08_TOKEN);
  const pass4b = contextRes.status === 200 && contextRes.data?.authorized === true;
  console.log(`  [4b] Course Context Resolution -> HTTP ${contextRes.status}, Authorized: ${contextRes.data?.authorized}, Course: ${contextRes.data?.courseTitle}: ${pass4b ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'downstream-course-context-integration', status: pass4b ? 'PASS' : 'FAIL', code: contextRes.status });

  // 4b2: Student AI Profile context (calls user-service)
  const profileRes = await requestJson('GET', '/api/v1/ai/context', null, STUDENT08_TOKEN);
  const pass4b2 = profileRes.status === 200 && profileRes.data?.studentId;
  console.log(`  [4b2] Student Profile Context -> HTTP ${profileRes.status}, StudentId: ${profileRes.data?.studentId}: ${pass4b2 ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'downstream-user-profile-integration', status: pass4b2 ? 'PASS' : 'FAIL', code: profileRes.status });

  // 4c: Downstream non-existent course error handling
  const badCourse = await requestJson('GET', '/api/v1/ai/learning/summary?courseId=999999', null, STUDENT08_TOKEN);
  const pass4c = badCourse.status === 403 || badCourse.status === 404 || badCourse.status === 503;
  console.log(`  [4c] Downstream non-existent course handling -> HTTP ${badCourse.status}: ${pass4c ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'downstream-nonexistent-course-handling', status: pass4c ? 'PASS' : 'FAIL', code: badCourse.status });

  // 5. SSE Streaming
  console.log('\n>>> [5/7] Testing Server-Sent Events (SSE) Streaming Chat...');
  const sseRes = await testSseStream(
    '/api/v1/ai/chat/stream',
    { conversationId: convId, courseId: 300, message: 'Explain Java variables and memory types' },
    STUDENT08_TOKEN
  );
  const pass5 = sseRes.status === 200 && sseRes.contentType.includes('text/event-stream') && sseRes.rawLength > 100;
  console.log(`  [5] SSE Streaming -> HTTP ${sseRes.status}, Content-Type: ${sseRes.contentType}, Raw Length: ${sseRes.rawLength} chars: ${pass5 ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'sse-streaming-chat', status: pass5 ? 'PASS' : 'FAIL', code: sseRes.status });

  // 6. All Seven Modular AI Capabilities
  console.log('\n>>> [6/7] Testing All Seven Modular Student Capabilities...');
  const capabilities = [
    { name: '1. Explain Concept (Tutor)', path: '/api/v1/ai/capabilities/explain', body: { courseId: 300, topic: 'Polymorphism and Method Overriding', difficulty: 'INTERMEDIATE' } },
    { name: '2. Summarize Lecture (Assistant)', path: '/api/v1/ai/capabilities/summarize', body: { courseId: 300, lectureId: 1, format: 'BULLETS' } },
    { name: '3. Code Review (Mentor)', path: '/api/v1/ai/capabilities/code-review', body: { courseId: 300, codeSnippet: 'public int divide(int a, int b) { return a / b; }', language: 'java' } },
    { name: '4. Practice Quiz (Assessment)', path: '/api/v1/ai/capabilities/practice-quiz', body: { courseId: 300, topic: 'Java Exception Handling', questionCount: 2 } },
    { name: '5. Study Notes (Notes & Revision)', path: '/api/v1/ai/capabilities/notes', body: { courseId: 300, lectureId: 1, format: 'KEY_TAKEAWAYS' } },
    { name: '6. Career Roadmap (Career Mentor)', path: '/api/v1/ai/capabilities/career-roadmap?goal=Backend+Java+Developer', isGet: true },
    { name: '7. Mock Interview (Interview Prep)', path: '/api/v1/ai/capabilities/interview-practice?courseId=300&topic=Java+Core+and+Data+Structures', isGet: true },
  ];

  for (const cap of capabilities) {
    const res = cap.isGet
      ? await requestJson('GET', cap.path, null, STUDENT08_TOKEN)
      : await requestJson('POST', cap.path, cap.body, STUDENT08_TOKEN);
    const pass = res.status === 200 && res.data?.content && res.data.content.length > 50;
    console.log(`  ${cap.name} -> HTTP ${res.status}, Length: ${res.data?.content?.length || 0} chars: ${pass ? 'PASS' : 'FAIL'}`);
    report.push({ test: `capability-${cap.name}`, status: pass ? 'PASS' : 'FAIL', code: res.status });
  }

  // 7. Study Plans & Feedback
  console.log('\n>>> [7/7] Testing Study Plans & Feedback Submission...');
  const studyPlan = await requestJson('POST', '/api/v1/ai/learning/study-plans', {
    courseId: 300,
    targetCompletionWeeks: 4,
    dailyStudyMinutes: 45,
    focusAreas: ['Core Java', 'Data Structures']
  }, STUDENT08_TOKEN);
  const pass7a = studyPlan.status === 200 && studyPlan.data?.milestones?.length > 0;
  console.log(`  [7a] Create Study Plan -> HTTP ${studyPlan.status}, Milestones: ${studyPlan.data?.milestones?.length || 0}: ${pass7a ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'study-plan-creation', status: pass7a ? 'PASS' : 'FAIL', code: studyPlan.status });

  const feedback = await requestJson('POST', '/api/v1/ai/learning/feedback', {
    messageUuid: 'a0000000-0000-0000-0000-000000000001',
    rating: 5,
    comment: 'Excellent explanation grounded in course materials.'
  }, STUDENT08_TOKEN);
  const pass7b = feedback.status === 200 && feedback.data?.success === true;
  console.log(`  [7b] Submit Feedback -> HTTP ${feedback.status}, Success: ${feedback.data?.success}: ${pass7b ? 'PASS' : 'FAIL'}`);
  report.push({ test: 'student-feedback-submission', status: pass7b ? 'PASS' : 'FAIL', code: feedback.status });

  console.log('\n================================================================');
  const allPass = report.every(r => r.status === 'PASS');
  console.log(`VERIFICATION SUMMARY: ${report.filter(r => r.status === 'PASS').length}/${report.length} TESTS PASSED`);
  console.log(`OVERALL RESULT: ${allPass ? 'ALL TESTS PASSED (PASS)' : 'TESTS FAILED (FAIL)'}`);
  console.log('================================================================');
}

runVerification().catch(err => {
  console.error('Verification script failed:', err);
  process.exit(1);
});
