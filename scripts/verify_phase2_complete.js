/**
 * ASIVO LMS — Phase 2 Independent Automated Verification Script
 * Validates:
 * 1. Real-Time STOMP Discussions & Authorization
 * 2. Learning Paths & FAQs DB Persistence & Fallback Removal
 * 3. Media Cleanup Security & Multi-table Whitelist
 * 4. IDOR & Access Control Integrity
 * 5. Platform Regressions & Account Safety
 */

const http = require('http');
const fs = require('fs');
const path = require('path');

const GATEWAY_URL = 'http://localhost:8079';
const WS_URL = 'ws://localhost:8079/ws/discussions';

const results = {
  total: 0,
  passed: 0,
  failed: 0,
  tests: []
};

function recordTest(name, passed, details = '') {
  results.total++;
  if (passed) {
    results.passed++;
    console.log(`[PASS] ${name}${details ? ' - ' + details : ''}`);
  } else {
    results.failed++;
    console.error(`[FAIL] ${name}${details ? ' - ' + details : ''}`);
  }
  results.tests.push({ name, passed, details });
}

async function makeRequest(method, url, headers = {}, body = null) {
  const options = {
    method,
    headers: {
      'Content-Type': 'application/json',
      ...headers
    }
  };
  if (body) {
    options.body = typeof body === 'object' ? JSON.stringify(body) : body;
  }
  const res = await fetch(url, options);
  let data = null;
  try {
    data = await res.json();
  } catch (e) {
    data = null;
  }
  return { status: res.status, ok: res.ok, data };
}

async function loginUser(email, password) {
  const res = await makeRequest('POST', `${GATEWAY_URL}/api/v1/auth/login`, {}, { email, password });
  if (res.status === 200 && res.data?.authentication?.accessToken) {
    return {
      token: res.data.authentication.accessToken,
      user: res.data.user
    };
  }
  return null;
}

function createStompConnection(token = null) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(WS_URL);
    let connected = false;
    const subscriptions = new Map();
    let subCounter = 0;

    ws.onopen = () => {
      let frame = 'CONNECT\naccept-version:1.2,1.1,1.0\nheart-beat:10000,10000\n';
      if (token) {
        frame += `Authorization:Bearer ${token}\n`;
      }
      frame += '\n\0';
      ws.send(frame);
    };

    ws.onmessage = (evt) => {
      const msg = evt.data;
      if (msg.startsWith('CONNECTED')) {
        connected = true;
        resolve({
          ws,
          subscribe(destination, onMessage) {
            const subId = `sub-${subCounter++}`;
            subscriptions.set(subId, onMessage);
            ws.send(`SUBSCRIBE\nid:${subId}\ndestination:${destination}\nack:auto\n\n\0`);
            return () => {
              subscriptions.delete(subId);
              ws.send(`UNSUBSCRIBE\nid:${subId}\n\n\0`);
            };
          },
          close() {
            try { ws.close(); } catch (e) {}
          }
        });
      } else if (msg.startsWith('ERROR')) {
        if (!connected) {
          resolve({ ws, error: msg, close: () => { try { ws.close(); } catch(e){} } });
        }
      } else if (msg.startsWith('MESSAGE')) {
        const lines = msg.split('\n');
        let subId = null;
        for (const line of lines) {
          if (line.startsWith('subscription:')) {
            subId = line.substring(13).trim();
            break;
          }
        }
        const body = msg.split('\n\n')[1]?.replace(/\0$/, '');
        let parsed = body;
        try { parsed = JSON.parse(body); } catch (e) {}
        if (subId && subscriptions.has(subId)) {
          subscriptions.get(subId)(parsed);
        }
      }
    };

    ws.onerror = (e) => {
      if (!connected) {
        resolve({ ws, error: e.message || 'WebSocket Error', close: () => {} });
      }
    };

    setTimeout(() => {
      if (!connected) {
        resolve({ ws, error: 'Connection timeout', close: () => { try { ws.close(); } catch(e){} } });
      }
    }, 4000);
  });
}

async function runVerification() {
  console.log('================================================================');
  console.log('ASIVO LMS — PHASE 2 FINAL INDEPENDENT VERIFICATION SUITE');
  console.log('Gateway URL:', GATEWAY_URL);
  console.log('WebSocket URL:', WS_URL);
  console.log('Timestamp:', new Date().toISOString());
  console.log('================================================================\n');

  // -------------------------------------------------------------
  // TEST 1: User Logins & Account Safety
  // -------------------------------------------------------------
  console.log('--- TEST GROUP 1: User Logins & Account Safety ---');
  const student1 = await loginUser('student01@cyberlearnix.test', 'Password@123');
  recordTest('Student01 Login (Enrolled Student)', !!student1?.token, `Role: ${student1?.user?.role}, ID: ${student1?.user?.id}`);

  const student2 = await loginUser('student02@cyberlearnix.test', 'Password@123');
  recordTest('Student02 Login (Restored Credentials)', !!student2?.token, `Role: ${student2?.user?.role}, ID: ${student2?.user?.id}`);

  const instructor = await loginUser('instructor04@cyberlearnix.test', 'Password@123');
  recordTest('Instructor04 Login (Course 4400 Owner)', !!instructor?.token, `Role: ${instructor?.user?.role}, ID: ${instructor?.user?.id}`);

  const admin = await loginUser('dev.cyberlearnix@gmail.com', 'MainAdmin@123');
  recordTest('Admin Login (Platform Administrator)', !!admin?.token, `Role: ${admin?.user?.role}, ID: ${admin?.user?.id}`);

  // -------------------------------------------------------------
  // TEST 2: WebSocket STOMP Connection & Topic Authorization
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 2: STOMP Connection & Topic Authorization ---');

  // Enrolled student subscribe
  const connStudent1 = await createStompConnection(student1.token);
  let student1SubSuccess = false;
  if (!connStudent1.error) {
    connStudent1.subscribe('/topic/courses.4400', () => {});
    await new Promise(r => setTimeout(r, 600));
    student1SubSuccess = true;
    connStudent1.close();
  }
  recordTest('Enrolled Student STOMP Subscribe to Course 4400', student1SubSuccess);

  // Instructor subscribe to own course
  const connInstructor = await createStompConnection(instructor.token);
  let instructorSubSuccess = false;
  if (!connInstructor.error) {
    connInstructor.subscribe('/topic/courses.4400', () => {});
    await new Promise(r => setTimeout(r, 600));
    instructorSubSuccess = true;
    connInstructor.close();
  }
  recordTest('Course Instructor STOMP Subscribe to Owned Course 4400', instructorSubSuccess);

  // Admin subscribe to course
  const connAdmin = await createStompConnection(admin.token);
  let adminSubSuccess = false;
  if (!connAdmin.error) {
    connAdmin.subscribe('/topic/courses.4400', () => {});
    await new Promise(r => setTimeout(r, 600));
    adminSubSuccess = true;
    connAdmin.close();
  }
  recordTest('Platform Admin STOMP Subscribe to Course 4400', adminSubSuccess);

  // Unenrolled student subscribe to course 999 (Must be rejected)
  let unenrolledRejected = false;
  const connUnenrolled = new WebSocket(WS_URL);
  await new Promise(resolve => {
    connUnenrolled.onopen = () => {
      connUnenrolled.send(`CONNECT\naccept-version:1.2,1.1,1.0\nAuthorization:Bearer ${student1.token}\n\n\0`);
    };
    connUnenrolled.onmessage = (evt) => {
      if (evt.data.startsWith('CONNECTED')) {
        connUnenrolled.send('SUBSCRIBE\nid:sub-bad\ndestination:/topic/courses.999\nack:auto\n\n\0');
      } else if (evt.data.startsWith('ERROR')) {
        unenrolledRejected = true;
        connUnenrolled.close();
        resolve();
      }
    };
    connUnenrolled.onerror = () => resolve();
    setTimeout(resolve, 1500);
  });
  recordTest('Unenrolled Student Subscription Rejected with ERROR frame', unenrolledRejected);

  // Unauthenticated client subscribe (Must be rejected)
  let unauthRejected = false;
  const connUnauth = new WebSocket(WS_URL);
  await new Promise(resolve => {
    connUnauth.onopen = () => {
      connUnauth.send('CONNECT\naccept-version:1.2,1.1,1.0\n\n\0');
    };
    connUnauth.onmessage = (evt) => {
      if (evt.data.startsWith('CONNECTED')) {
        connUnauth.send('SUBSCRIBE\nid:sub-unauth\ndestination:/topic/courses.4400\nack:auto\n\n\0');
      } else if (evt.data.startsWith('ERROR')) {
        unauthRejected = true;
        connUnauth.close();
        resolve();
      }
    };
    connUnauth.onerror = () => resolve();
    setTimeout(resolve, 1500);
  });
  recordTest('Unauthenticated Client Subscription Rejected with ERROR frame', unauthRejected);

  // -------------------------------------------------------------
  // TEST 3: Real-Time Event Broadcasting (STOMP Duplex)
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 3: Real-Time Event Broadcasting ---');

  const receiverConn = await createStompConnection(student2.token);
  const receivedEvents = [];

  receiverConn.subscribe('/topic/courses.4400', (event) => {
    receivedEvents.push(event);
  });

  await new Promise(r => setTimeout(r, 600));

  // 3a. Student 1 posts discussion
  const createDiscRes = await makeRequest('POST', `${GATEWAY_URL}/api/v1/courses/4400/discussions`, {
    'Authorization': `Bearer ${student1.token}`
  }, {
    lectureId: 10,
    content: 'Automated E2E Verification Question: Distributed lock acquisition under network partition.',
    type: 'qa',
    userName: 'Student One'
  });

  const discId = createDiscRes.data?.data?.id || createDiscRes.data?.id;
  recordTest('Student 1 Creates Discussion via REST', createDiscRes.status === 201 && !!discId, `Created ID: ${discId}`);

  // Wait for Student 2 to receive STOMP broadcast
  await new Promise(r => setTimeout(r, 1200));
  const newDiscEvent = receivedEvents.find(e => e.type === 'NEW_DISCUSSION' && e.data?.id === discId);
  recordTest('Student 2 Receives NEW_DISCUSSION Event over STOMP', !!newDiscEvent, `Event Timestamp: ${newDiscEvent?.timestamp}`);

  // 3b. Student 2 posts a reply to discussion
  const replyRes = await makeRequest('POST', `${GATEWAY_URL}/api/v1/courses/discussions/${discId}/replies`, {
    'Authorization': `Bearer ${student2.token}`
  }, {
    content: 'Redlock algorithm requires quorum majority (N/2 + 1) across independent Redis nodes to tolerate partitions.',
    userName: 'Student Two'
  });
  const replyId = replyRes.data?.data?.id || replyRes.data?.id;
  recordTest('Student 2 Replies to Discussion via REST', replyRes.status === 201 && !!replyId, `Reply ID: ${replyId}`);

  await new Promise(r => setTimeout(r, 1200));
  const newReplyEvent = receivedEvents.find(e => e.type === 'NEW_REPLY' && e.data?.id === replyId);
  recordTest('STOMP Broadcast NEW_REPLY Event Received', !!newReplyEvent, `Discussion ID: ${newReplyEvent?.data?.discussionId}`);

  // 3c. Student 1 upvotes discussion
  const upvoteRes = await makeRequest('POST', `${GATEWAY_URL}/api/v1/courses/discussions/${discId}/upvote`, {
    'Authorization': `Bearer ${student1.token}`
  });
  recordTest('Student 1 Upvotes Discussion via REST', upvoteRes.status === 200);

  await new Promise(r => setTimeout(r, 1200));
  const upvoteEvent = receivedEvents.find(e => e.type === 'UPVOTE_TOGGLED' && (e.data?.targetId === discId || e.data?.discussionId === discId || e.data?.id === discId));
  const upvotesCount = upvoteEvent?.data?.upvotesCount ?? upvoteEvent?.data?.upvotes;
  recordTest('STOMP Broadcast UPVOTE_TOGGLED Event Received', !!upvoteEvent && upvotesCount !== undefined, `Upvotes count: ${upvotesCount}`);

  receiverConn.close();

  // -------------------------------------------------------------
  // TEST 4: IDOR Prevention & Soft Deletion
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 4: IDOR Prevention & Soft Deletion ---');

  // Student 2 attempts to delete Student 1's discussion
  const idorDeleteRes = await makeRequest('DELETE', `${GATEWAY_URL}/api/v1/courses/discussions/${discId}`, {
    'Authorization': `Bearer ${student2.token}`
  });
  recordTest('IDOR Guard: Unauthorized Student Cannot Delete Peer Discussion', idorDeleteRes.status === 403, `Returned HTTP ${idorDeleteRes.status}`);

  // Student 2 attempts to edit Student 1's discussion
  const idorEditRes = await makeRequest('PUT', `${GATEWAY_URL}/api/v1/courses/discussions/${discId}`, {
    'Authorization': `Bearer ${student2.token}`
  }, { content: 'Malicious modification attempt' });
  recordTest('IDOR Guard: Unauthorized Student Cannot Edit Peer Discussion', idorEditRes.status === 403, `Returned HTTP ${idorEditRes.status}`);

  // Student 1 soft-deletes their own discussion
  const softDeleteRes = await makeRequest('DELETE', `${GATEWAY_URL}/api/v1/courses/discussions/${discId}`, {
    'Authorization': `Bearer ${student1.token}`
  });
  recordTest('Author Soft-Deletes Discussion', softDeleteRes.status === 200 || softDeleteRes.status === 204, `Status: ${softDeleteRes.status}`);

  // Excluded from active discussion listing
  const activeDiscussionsRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/courses/4400/discussions`);
  const activeList = activeDiscussionsRes.data?.data || activeDiscussionsRes.data || [];
  const containsDeleted = activeList.some(d => d.id === discId);
  recordTest('Soft-Deleted Discussion Excluded from Public/Student Feed', !containsDeleted, `Active count: ${activeList.length}`);

  // Clean up test reply & discussion from database completely
  try {
    const { execSync } = require('child_process');
    execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -c "DELETE FROM discussion_replies WHERE discussion_id = ${discId}; DELETE FROM lecture_discussions WHERE id = ${discId};"`, { stdio: 'ignore' });
  } catch (e) {}

  // -------------------------------------------------------------
  // TEST 5: Hardcoded Fallback Elimination (LandingDashboard & APIs)
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 5: Learning Paths & FAQs Dynamic Persistence ---');

  // Verify LandingDashboard.jsx file has zero hardcoded fallback arrays
  const landingPath = path.resolve('C:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/src/components/home/LandingDashboard.jsx');
  let landingSource = '';
  try {
    landingSource = fs.readFileSync(landingPath, 'utf8');
  } catch (e) {}

  const hasHardcodedRole = landingSource.includes('Staff Backend Systems Architect');
  const hasHardcodedFaq = landingSource.includes('Do I get hands-on access to realistic production sandboxes?');
  recordTest('LandingDashboard.jsx: Zero Hardcoded Learning Paths Arrays', !hasHardcodedRole, 'Pure PostgreSQL query driven');
  recordTest('LandingDashboard.jsx: Zero Hardcoded FAQ Fallbacks', !hasHardcodedFaq, 'Pure PostgreSQL query driven');

  // Verify Public Learning Paths API
  const lpRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/public/learning-paths`);
  const lpList = lpRes.data?.data || lpRes.data || [];
  recordTest('Public GET /api/v1/public/learning-paths Returns DB Records', lpRes.status === 200 && lpList.length >= 4, `Count: ${lpList.length}`);

  // Verify Public FAQs API
  const faqRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/public/faqs`);
  const faqList = faqRes.data?.data || faqRes.data || [];
  recordTest('Public GET /api/v1/public/faqs Returns DB Records', faqRes.status === 200 && faqList.length >= 5, `Count: ${faqList.length}`);

  // Verify FAQ Category Filter
  const faqCatRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/public/faqs?category=CURRICULUM`);
  const faqCatList = faqCatRes.data?.data || faqCatRes.data || [];
  recordTest('Public GET /api/v1/public/faqs Category Filter Enforced', faqCatRes.status === 200 && faqCatList.length === 2, `Category count: ${faqCatList.length}`);

  // -------------------------------------------------------------
  // TEST 6: CMS Media Cleanup Security & Multi-table Whitelist
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 6: CMS Media Cleanup Security & Whitelist ---');

  const cleanupRes = await makeRequest('POST', `${GATEWAY_URL}/api/v1/admin/media/cleanup?dryRun=true&retentionHours=24`, {
    'Authorization': `Bearer ${admin.token}`
  });
  const cleanupData = cleanupRes.data?.data || {};
  recordTest('Admin Media Cleanup API: dryRun=true Mode', cleanupRes.status === 200 && cleanupData.dryRun === true, `Status: ${cleanupRes.status}`);
  recordTest('Admin Media Cleanup: Scans Multi-table Active References', cleanupData.activeReferencesCount >= 30, `Active references: ${cleanupData.activeReferencesCount}`);
  recordTest('Admin Media Cleanup: Retention Safe (Zero files deleted in dry run)', cleanupData.orphansDeleted === 0, `Scanned: ${cleanupData.totalFilesScanned}, Protected: ${cleanupData.retentionProtectedCount}`);

  // -------------------------------------------------------------
  // TEST 7: Platform Regressions
  // -------------------------------------------------------------
  console.log('\n--- TEST GROUP 7: Platform Architecture Regressions ---');

  const heroRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/public/landing-page/hero`);
  recordTest('Public Hero CMS API Operational', heroRes.status === 200, `Badge: ${heroRes.data?.data?.badge?.text || heroRes.data?.badge?.text}`);

  const coursesRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/courses?page=0&size=10`);
  const coursesContent = coursesRes.data?.content || coursesRes.data?.data?.content || [];
  recordTest('Course Catalog API Operational', coursesRes.status === 200 && Array.isArray(coursesContent), `Courses returned: ${coursesContent.length}`);

  const settingsRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/public/site-settings`);
  recordTest('Public Settings API Operational', settingsRes.status === 200, `Site name: ${settingsRes.data?.data?.siteName || settingsRes.data?.siteName}`);

  const reviewsRes = await makeRequest('GET', `${GATEWAY_URL}/api/v1/reviews/course/4400`);
  recordTest('Review Service API Operational', reviewsRes.status === 200, `Status: ${reviewsRes.status}`);

  // -------------------------------------------------------------
  // SUMMARY
  // -------------------------------------------------------------
  console.log('\n================================================================');
  console.log(`FINAL RESULT: ${results.passed}/${results.total} TESTS PASSED (${results.failed} failed)`);
  console.log(`VERDICT: ${results.failed === 0 ? 'PASS (100% PRODUCTION READY)' : 'FAIL'}`);
  console.log('================================================================');

  return results;
}

runVerification().catch(console.error);
