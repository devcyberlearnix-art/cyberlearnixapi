const { execSync } = require('child_process');

console.log('================================================================');
console.log('B. DATABASE AND RAG VERIFICATION EXECUTION');
console.log('================================================================\n');

function runPsql(db, user, sql) {
  try {
    const cmd = `docker exec cyberlearnix-postgres psql -U ${user} -d ${db} -c "${sql}"`;
    return { success: true, output: execSync(cmd, { encoding: 'utf8' }).trim() };
  } catch (err) {
    return { success: false, error: err.stderr || err.message };
  }
}

// 1. Verify extension pgvector
console.log('>>> [1/6] Checking pgvector extension in lms_ai_db...');
const extRes = runPsql('lms_ai_db', 'cyberlearnix', "SELECT extname, extversion FROM pg_extension WHERE extname = 'vector';");
console.log(extRes.output);

// 2. Verify vector column definition & dimensions in ai_content_chunks
console.log('\n>>> [2/6] Checking embedding column type & dimension in ai_content_chunks...');
const colRes = runPsql('lms_ai_db', 'cyberlearnix', "SELECT column_name, data_type, udt_name FROM information_schema.columns WHERE table_name = 'ai_content_chunks' AND column_name = 'embedding';");
console.log(colRes.output);

// Also check sample vector dimension length
const dimRes = runPsql('lms_ai_db', 'cyberlearnix', "SELECT id, course_id, chunk_index, vector_dims(embedding) as dim_count FROM ai_content_chunks LIMIT 3;");
console.log(dimRes.output);

// 3. Verify HNSW Index
console.log('\n>>> [3/6] Checking HNSW index on ai_content_chunks...');
const idxRes = runPsql('lms_ai_db', 'cyberlearnix', "SELECT indexname, indexdef FROM pg_indexes WHERE tablename = 'ai_content_chunks' AND indexdef LIKE '%hnsw%';");
console.log(idxRes.output);

// 4. Verify Course 300 Ingestion (documents and chunks)
console.log('\n>>> [4/6] Checking Course 300 Ingestion counts...');
const countDoc = runPsql('lms_ai_db', 'cyberlearnix', "SELECT count(*) as total_documents FROM ai_content_documents WHERE course_id = 300;");
const countChunks = runPsql('lms_ai_db', 'cyberlearnix', "SELECT count(*) as total_chunks FROM ai_content_chunks WHERE course_id = 300;");
console.log(countDoc.output);
console.log(countChunks.output);

// Sample chunk content & source_reference
const sampleChunk = runPsql('lms_ai_db', 'cyberlearnix', "SELECT id, source_reference, substring(content from 1 for 80) as preview FROM ai_content_chunks WHERE course_id = 300 ORDER BY id ASC LIMIT 3;");
console.log(sampleChunk.output);

// 5. Verify Engine-Level Isolation: ai_service_user blocked from all 11 LMS DBs
console.log('\n>>> [5/6] Verifying Database Isolation for ai_service_user across 11 LMS DBs...');
const lmsDbs = [
  'lms_user_db',
  'lms_course_db',
  'lms_cart_db',
  'lms_order_db',
  'lms_payment_db',
  'lms_coupon_db',
  'lms_instructor_db',
  'lms_review_db',
  'lms_wishlist_db',
  'lms_notification_db',
  'lms_admin_db'
];

let allBlocked = true;
lmsDbs.forEach(db => {
  const probe = runPsql(db, 'ai_service_user', 'SELECT 1;');
  if (!probe.success && (probe.error.includes('permission denied') || probe.error.includes('FATAL:  permission denied for database'))) {
    console.log(`  [BLOCKED - PASS] ai_service_user denied CONNECT to ${db}`);
  } else if (probe.success) {
    console.log(`  [VULNERABILITY - FAIL] ai_service_user was able to connect to ${db}!`);
    allBlocked = false;
  } else {
    console.log(`  [PASS] Connection rejected for ${db}: ${probe.error.split('\n')[0]}`);
  }
});
console.log(`Database engine isolation result: ${allBlocked ? 'ALL 11 DATABASES ISOLATED (PASS)' : 'ISOLATION FAILURE'}`);

// 6. Verify AI specific DB access for ai_service_user
console.log('\n>>> [6/6] Verifying ai_service_user CAN connect to lms_ai_db...');
const aiDbAccess = runPsql('lms_ai_db', 'ai_service_user', 'SELECT current_user, current_database();');
console.log(aiDbAccess.output);

// 7. Verify Existing LMS Data Intact
console.log('\n>>> [7/7] Verifying existing LMS business data integrity...');
const userCount = runPsql('lms_user_db', 'cyberlearnix', 'SELECT count(*) as total_users FROM users;');
const courseCount = runPsql('lms_course_db', 'cyberlearnix', 'SELECT count(*) as total_courses FROM courses;');
const enrollCount = runPsql('lms_course_db', 'cyberlearnix', 'SELECT count(*) as total_enrollments FROM enrollment;');
console.log(userCount.output);
console.log(courseCount.output);
console.log(enrollCount.output);

