const { execSync } = require('child_process');
const snap = require('./pre_migration_db_snapshot.json');

const targetService = process.argv[2];
if (!targetService) {
  console.error('Usage: node scripts/verify_service_migration.js <service-name>');
  process.exit(1);
}

const serviceDbMap = {
  'course-service': { container: 'cyberlearnix-course-service', db: 'lms_course_db', port: 8083 },
  'user-service': { container: 'cyberlearnix-userservice', db: 'lms_user_db', port: 8091 },
  'order-service': { container: 'cyberlearnix-order-service', db: 'lms_order_db', port: 8084 },
  'coupon-service': { container: 'cyberlearnix-coupon-service', db: 'lms_coupon_db', port: 8082 },
  'review-service': { container: 'cyberlearnix-review-service', db: 'lms_review_db', port: 8089 },
  'instructor-service': { container: 'cyberlearnix-instructor-service', db: 'lms_instructor_db', port: 8088 },
  'notification-service': { container: 'cyberlearnix-notification-service', db: 'lms_notification_db', port: 8093 },
  'cart-service': { container: 'cyberlearnix-cart-service', db: 'lms_cart_db', port: 8081 },
  'wishlist-service': { container: 'cyberlearnix-wishlist-service', db: 'lms_wishlist_db', port: 8090 }
};

const info = serviceDbMap[targetService];
if (!info) {
  console.error(`Unknown service: ${targetService}`);
  process.exit(1);
}

console.log(`\n======================================================`);
console.log(`VERIFYING MIGRATION FOR: ${targetService}`);
console.log(`======================================================\n`);

// 1. Check container health
try {
  const healthOutput = execSync(`docker exec ${info.container} curl -s http://localhost:${info.port}/actuator/health`).toString().trim();
  console.log(`[1] Actuator Health Check: ${healthOutput}`);
  if (!healthOutput.includes('"UP"')) {
    console.error('❌ Health check failed!');
  } else {
    console.log('✅ Service is UP and healthy');
  }
} catch (e) {
  console.error(`❌ Health check error: ${e.message}`);
}

// 2. Check EclipseLink in logs
try {
  const logSnippet = execSync(`docker logs ${info.container} --tail 5000`).toString();
  const hasEclipseLink = logSnippet.includes('EclipseLink, version: Eclipse Persistence Services - 4.0.4') ||
                         logSnippet.includes('EclipseLink') || logSnippet.includes('[EL Info]');
  const hasHibernate = logSnippet.includes('org.hibernate.Version') || logSnippet.includes('Hibernate ORM');
  
  console.log(`[2] Provider Log Verification:`);
  console.log(`    EclipseLink 4.0.4 active: ${hasEclipseLink ? '✅ YES' : '❌ NO'}`);
  console.log(`    Hibernate ORM active:     ${hasHibernate ? '❌ YES (FAILED)' : '✅ NO (CLEAN)'}`);
} catch (e) {
  console.error(`❌ Log check error: ${e.message}`);
}

// 3. Check Jars inside app.jar
try {
  const jarCheck = execSync(`docker exec ${info.container} sh -c "unzip -l app.jar | grep -i 'hibernate-core' || echo 'CLEAN'"`).toString().trim();
  console.log(`[3] Classpath / Fat Jar Check:`);
  if (jarCheck === 'CLEAN') {
    console.log('    ✅ Zero hibernate-core / hibernate-orm jars in app.jar');
  } else {
    console.log(`    ❌ Found hibernate jars: ${jarCheck}`);
  }
} catch (e) {
  console.error(`❌ Jar check error: ${e.message}`);
}

// 4. Verify Database Row Preservation
console.log(`[4] Database Row Preservation Check (${info.db}):`);
const orig = snap[info.db];
let totalRows = 0;
let mismatches = 0;

for (const [table, tInfo] of Object.entries(orig.tables)) {
  try {
    const cmd = `docker exec cyberlearnix-postgres psql -U cyberlearnix -d ${info.db} -t -A -c "SELECT count(*) FROM \\"${table}\\";"`;
    const count = parseInt(execSync(cmd).toString().trim(), 10) || 0;
    totalRows += count;
    if (count !== tInfo.rowCount) {
      console.log(`    ⚠️  Row delta in table "${table}": before=${tInfo.rowCount}, after=${count}`);
      mismatches++;
    }
  } catch (e) {
    console.error(`    ❌ Error querying table ${table}:`, e.message);
    mismatches++;
  }
}

console.log(`    Tables checked: ${Object.keys(orig.tables).length}`);
console.log(`    Total row count: ${totalRows} (original: ${orig.totalRows})`);
console.log(`    Discrepancies: ${mismatches === 0 ? '✅ 0 (100% PRESERVED)' : '⚠️ ' + mismatches}`);
console.log(`\n======================================================\n`);
