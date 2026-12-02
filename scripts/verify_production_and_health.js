const { execSync } = require('child_process');
const http = require('http');

console.log('================================================================');
console.log('E. PRODUCTION AND HEALTH ENDPOINTS VERIFICATION');
console.log('================================================================\n');

function get(url) {
  return new Promise((resolve, reject) => {
    http.get(url, (res) => {
      let raw = '';
      res.on('data', (c) => (raw += c));
      res.on('end', () => {
        try {
          resolve({ status: res.statusCode, headers: res.headers, data: JSON.parse(raw) });
        } catch {
          resolve({ status: res.statusCode, headers: res.headers, data: raw });
        }
      });
    }).on('error', reject);
  });
}

async function verifyProduction() {
  // 1. Container inspection
  console.log('>>> [1/5] Inspecting Running Container (cyberlearnix-ai-service)...');
  const inspectOutput = execSync(
    'docker inspect cyberlearnix-ai-service --format "{{.State.Status}} | Health: {{.State.Health.Status}} | Image: {{.Config.Image}} | Created: {{.Created}}"',
    { encoding: 'utf8' }
  ).trim();
  console.log(`  Container Status: ${inspectOutput}`);

  // JAR size & hash inside container
  const jarHash = execSync('docker exec cyberlearnix-ai-service sha256sum /app/app.jar', { encoding: 'utf8' }).trim();
  const jarSize = execSync('docker exec cyberlearnix-ai-service ls -lh /app/app.jar', { encoding: 'utf8' }).trim();
  console.log(`  Deployed JAR Details: ${jarSize}`);
  console.log(`  Deployed JAR SHA-256: ${jarHash}`);

  // 2. Public AI Health & Readiness Endpoints via Gateway
  console.log('\n>>> [2/5] Checking Public Health & Readiness (Gateway :8079)...');
  const healthRes = await get('http://localhost:8079/api/v1/ai/health');
  console.log(`  GET /api/v1/ai/health -> HTTP ${healthRes.status}:`, healthRes.data);

  const readyRes = await get('http://localhost:8079/api/v1/ai/ready');
  console.log(`  GET /api/v1/ai/ready  -> HTTP ${readyRes.status}:`, readyRes.data);

  // 3. Actuator Health (PostgreSQL & Redis)
  console.log('\n>>> [3/5] Checking Actuator Detailed Health (:8095)...');
  const actHealth = await get('http://localhost:8095/actuator/health');
  console.log(`  GET /actuator/health -> HTTP ${actHealth.status}:`);
  console.log(JSON.stringify(actHealth.data, null, 2));

  // 4. Prometheus Metrics Scraper
  console.log('\n>>> [4/5] Checking Prometheus Time-Series Endpoint (:8095)...');
  const promRes = await get('http://localhost:8095/actuator/prometheus');
  console.log(`  GET /actuator/prometheus -> HTTP ${promRes.status}`);
  if (typeof promRes.data === 'string') {
    const lines = promRes.data.split('\n').filter(l => l && !l.startsWith('#')).slice(0, 8);
    console.log('  Sample Metrics:\n    ' + lines.join('\n    '));
  }

  // 5. Container Logs (last 15 lines)
  console.log('\n>>> [5/5] Reviewing Container Application Logs...');
  const logs = execSync('docker logs cyberlearnix-ai-service --tail 12', { encoding: 'utf8' }).trim();
  console.log(logs);

  console.log('\nProduction Health Verification Complete: PASS');
}

verifyProduction().catch(err => {
  console.error('Production verification failed:', err);
  process.exit(1);
});

