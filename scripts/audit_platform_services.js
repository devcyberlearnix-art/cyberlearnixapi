const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..');

// Service list
const SERVICE_DIRS = [
  'admin-service',
  'api-gateway',
  'cart-service',
  'coupon-service',
  'course-service',
  'instructor-service',
  'notification-service',
  'order-service',
  'payment-service',
  'review-service',
  'user-service',
  'wishlist-service'
];

function findFiles(dir, filter, results = []) {
  if (!fs.existsSync(dir)) return results;
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  for (const entry of entries) {
    const fullPath = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      if (entry.name !== 'build' && entry.name !== '.git' && entry.name !== '.gradle') {
        findFiles(fullPath, filter, results);
      }
    } else if (filter(entry.name)) {
      results.push(fullPath);
    }
  }
  return results;
}

// 1. Inspect properties for each service
const serviceMetadata = {};

SERVICE_DIRS.forEach(sName => {
  const sDir = path.join(ROOT_DIR, sName);
  const propFiles = findFiles(sDir, n => n.startsWith('application.') || n.startsWith('application-'));
  
  let port = 'unknown';
  let appName = sName;
  let contextPath = '';
  let dbUrl = '';

  propFiles.forEach(pf => {
    const content = fs.readFileSync(pf, 'utf8');
    const portMatch = content.match(/server\.port\s*=\s*(\$\{SERVER_PORT:)?([0-9]+)/);
    if (portMatch) port = portMatch[2];
    const appMatch = content.match(/spring\.application\.name\s*=\s*([^\s]+)/);
    if (appMatch) appName = appMatch[1];
    const ctxMatch = content.match(/server\.servlet\.context-path\s*=\s*([^\s]+)/);
    if (ctxMatch) contextPath = ctxMatch[1];
    const dbMatch = content.match(/spring\.datasource\.url\s*=\s*([^\s]+)/);
    if (dbMatch) dbUrl = dbMatch[1];
  });

  const controllerFiles = findFiles(sDir, n => n.endsWith('Controller.java'));

  serviceMetadata[sName] = {
    serviceName: sName,
    appName: appName,
    port: port,
    contextPath: contextPath,
    dbUrl: dbUrl,
    propertyFiles: propFiles.map(p => path.relative(ROOT_DIR, p)),
    controllers: controllerFiles.map(p => path.relative(ROOT_DIR, p)),
    controllerCount: controllerFiles.length
  };
});

console.log('--- SERVICE METADATA AUDIT ---');
console.log(JSON.stringify(serviceMetadata, null, 2));

// Save output to audit json
const outPath = path.join(ROOT_DIR, 'scripts', 'service_metadata_summary.json');
fs.writeFileSync(outPath, JSON.stringify(serviceMetadata, null, 2), 'utf8');
console.log(`Saved service metadata to ${outPath}`);

