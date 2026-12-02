const { execSync } = require('child_process');

async function test() {
  const loginRes = await fetch('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'student01@cyberlearnix.test', password: 'Password@123' })
  });
  const loginData = await loginRes.json();
  const token = loginData.authentication.accessToken;
  const studentId = loginData.user.id;
  console.log('Logged in student:', studentId);

  // Get lecture IDs for course 1000
  const cmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -t -A -c "SELECT l.id FROM sections s JOIN lectures l ON l.section_id = s.id WHERE s.course_id = 1000 ORDER BY l.id;"`;
  const lectureIds = execSync(cmd).toString().trim().split('\n').filter(Boolean);
  console.log(`Found ${lectureIds.length} lectures for course 1000:`, lectureIds);

  for (const lid of lectureIds) {
    const patchRes = await fetch(`http://localhost:8079/api/v1/progress/lectures/${lid}/complete`, {
      method: 'PATCH',
      headers: { Authorization: `Bearer ${token}` }
    });
    console.log(`Complete lecture ${lid}: HTTP ${patchRes.status}`);
  }

  // Check progress
  const progRes = await fetch('http://localhost:8079/api/v1/progress/courses/1000', {
    headers: { Authorization: `Bearer ${token}` }
  });
  const progData = await progRes.json();
  console.log('Progress after completing lectures:', progData);

  // Check enrollment in DB
  const enrollDb = execSync(`docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_course_db -t -A -c "SELECT status, progress, completed_at FROM enrollment WHERE student_id = '${studentId}' AND course_id = 1000;"`).toString().trim();
  console.log('DB Enrollment status:', enrollDb);

  // Try generating certificate
  const certRes = await fetch('http://localhost:8079/api/v1/certificates/courses/1000', {
    headers: { Authorization: `Bearer ${token}` }
  });
  const certData = await certRes.json();
  console.log('Certificate generation result:', certRes.status, certData);
}

test().catch(console.error);

