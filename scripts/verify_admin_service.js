const { execSync } = require('child_process');

console.log('--- ADMIN SERVICE VERIFICATION ---');
try {
  const health = execSync('docker exec cyberlearnix-admin-service curl -s http://localhost:8087/actuator/health').toString().trim();
  console.log('[1] Health:', health);
} catch (e) {
  console.log('[1] Health Error:', e.message);
}

try {
  const logs = execSync('docker logs cyberlearnix-admin-service --tail 5000').toString();
  const hasEl = logs.includes('EclipseLink');
  const hasHib = logs.includes('org.hibernate.Version');
  console.log('[2] EclipseLink 4.0.4 active:', hasEl ? '✅ YES' : '❌ NO');
  console.log('    Hibernate ORM active:    ', hasHib ? '❌ YES' : '✅ NO (CLEAN)');
} catch (e) {
  console.log('[2] Logs Error:', e.message);
}

try {
  const jar = execSync('docker exec cyberlearnix-admin-service unzip -l app.jar').toString();
  const hasHibJar = jar.toLowerCase().includes('hibernate-core');
  console.log('[3] Classpath check:         ', hasHibJar ? '❌ FOUND HIBERNATE' : '✅ ZERO HIBERNATE JARS');
} catch (e) {
  console.log('[3] Jar check error:', e.message);
}

try {
  const tables = execSync('docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_admin_db -t -A -c "SELECT count(*) FROM information_schema.tables WHERE table_schema=\'public\';"').toString().trim();
  console.log('[4] Tables in lms_admin_db:  ', tables);
} catch (e) {
  console.log('[4] DB check error:', e.message);
}

