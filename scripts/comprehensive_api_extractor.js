const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..');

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

// Map service to port and gateway routing prefixes
const SERVICE_INFO = {
  'admin-service': { port: 8087, appName: 'admin-service', db: 'PostgreSQL (lms_admin_db)' },
  'api-gateway': { port: 8080, appName: 'api-gateway', db: 'Redis (Cache & Rate Limiting)' },
  'cart-service': { port: 8081, appName: 'cart-service', db: 'PostgreSQL (lms_cart_db)' },
  'coupon-service': { port: 8082, appName: 'coupon-service', db: 'PostgreSQL (lms_coupon_db)' },
  'course-service': { port: 8083, appName: 'course-service', db: 'PostgreSQL (lms_course_db)' },
  'instructor-service': { port: 8088, appName: 'instructor-service', db: 'PostgreSQL (lms_instructor_db)' },
  'notification-service': { port: 8093, appName: 'notification-service', db: 'PostgreSQL (lms_notification_db) & Kafka' },
  'order-service': { port: 8084, appName: 'order-service', db: 'PostgreSQL (lms_order_db)' },
  'payment-service': { port: 8085, appName: 'payment-service', db: 'PostgreSQL (lms_payment_db)' },
  'review-service': { port: 8089, appName: 'review-service', db: 'PostgreSQL (lms_review_db)' },
  'user-service': { port: 8091, appName: 'userservice', db: 'PostgreSQL (lms_user_db)' },
  'wishlist-service': { port: 8090, appName: 'wishlist-service', db: 'PostgreSQL (lms_wishlist_db)' }
};

// Scan all controllers
const allEndpoints = [];
const controllerSummary = [];

// Helper to extract clean strings from annotation values
function cleanAnnotationValue(val) {
  if (!val) return '';
  let cleaned = val.trim();
  if (cleaned.startsWith('{') && cleaned.endsWith('}')) {
    cleaned = cleaned.slice(1, -1).trim();
  }
  const parts = cleaned.split(',').map(s => s.trim().replace(/^["']|["']$/g, ''));
  return parts[0] || '';
}

SERVICE_DIRS.forEach(serviceName => {
  const serviceDir = path.join(ROOT_DIR, serviceName);
  const javaFiles = findFiles(path.join(serviceDir, 'src', 'main', 'java'), n => n.endsWith('.java'));

  javaFiles.forEach(jPath => {
    const code = fs.readFileSync(jPath, 'utf8');
    if (!code.includes('@RestController') && !code.includes('@Controller')) return;

    const controllerName = path.basename(jPath, '.java');
    
    // Class-level RequestMapping
    let classBasePaths = [''];
    const classMappingMatch = code.match(/@RequestMapping\((?:value\s*=\s*)?(?:path\s*=\s*)?(\{[^}]+\}|"[^"]+")/);
    if (classMappingMatch) {
      const val = classMappingMatch[1].replace(/[{}]/g, '');
      classBasePaths = val.split(',').map(s => s.trim().replace(/^["']|["']$/g, '')).filter(Boolean);
      if (classBasePaths.length === 0) classBasePaths = [''];
    }

    controllerSummary.push({
      service: serviceName,
      controller: controllerName,
      classMapping: classBasePaths,
      path: path.relative(ROOT_DIR, jPath)
    });

    // Method parsing
    // Match method annotations and signature
    const methodRegex = /(@(?:GetMapping|PostMapping|PutMapping|PatchMapping|DeleteMapping|RequestMapping)\s*(?:\((?:[\s\S]*?)\))?)\s*(?:@[\w]+(?:\([\s\S]*?\))?\s*)*(?:public|protected|private)?\s+(?:final\s+)?([\w<>, ?\\[\\]]+)\s+(\w+)\s*\(([\s\S]*?)\)/g;

    let mMatch;
    while ((mMatch = methodRegex.exec(code)) !== null) {
      const annotBlock = mMatch[1];
      const returnType = mMatch[2].trim();
      const methodName = mMatch[3].trim();
      const paramsBlock = mMatch[4].trim();

      // Extract HTTP method & path from annotation
      let httpMethod = 'GET';
      let methodPath = '';

      if (annotBlock.startsWith('@GetMapping')) httpMethod = 'GET';
      else if (annotBlock.startsWith('@PostMapping')) httpMethod = 'POST';
      else if (annotBlock.startsWith('@PutMapping')) httpMethod = 'PUT';
      else if (annotBlock.startsWith('@PatchMapping')) httpMethod = 'PATCH';
      else if (annotBlock.startsWith('@DeleteMapping')) httpMethod = 'DELETE';
      else if (annotBlock.startsWith('@RequestMapping')) {
        const methodAttrMatch = annotBlock.match(/method\s*=\s*(?:RequestMethod\.)?([A-Z]+)/);
        if (methodAttrMatch) httpMethod = methodAttrMatch[1];
      }

      const pathValMatch = annotBlock.match(/(?:value|path)\s*=\s*(\{[^}]+\}|"[^"]+")/) || annotBlock.match(/@\w+Mapping\s*\(\s*(\{[^}]+\}|"[^"]+")/);
      if (pathValMatch) {
        methodPath = cleanAnnotationValue(pathValMatch[1]);
      }

      // Check for @PreAuthorize
      let preAuth = '';
      const preAuthMatch = code.substring(Math.max(0, mMatch.index - 300), mMatch.index).match(/@PreAuthorize\s*\(\s*"([^"]+)"\s*\)/);
      if (preAuthMatch) preAuth = preAuthMatch[1];

      // Parse parameters
      const params = [];
      let isMultipart = false;
      const multipartFields = [];
      let requestBodyType = null;

      // Extract params
      const paramList = paramsBlock.split(',').map(p => p.trim()).filter(Boolean);
      paramList.forEach(pStr => {
        if (pStr.includes('@PathVariable')) {
          const varNameMatch = pStr.match(/@PathVariable(?:\((?:value\s*=\s*)?(?:name\s*=\s*)?"([^"]+)"\))?\s+([\w<>]+)\s+(\w+)/);
          const name = varNameMatch ? (varNameMatch[1] || varNameMatch[3]) : pStr.split(/\s+/).pop();
          const type = varNameMatch ? varNameMatch[2] : 'String';
          params.push({ kind: 'path', name: name.replace(/[^a-zA-Z0-9_]/g, ''), type: type, required: true });
        } else if (pStr.includes('@RequestParam')) {
          const qNameMatch = pStr.match(/@RequestParam(?:\((?:value\s*=\s*)?(?:name\s*=\s*)?"([^"]+)"(?:,\s*required\s*=\s*(true|false))?(?:,\s*defaultValue\s*=\s*"([^"]*)")?\))?\s+([\w<>]+)\s+(\w+)/);
          const name = qNameMatch ? (qNameMatch[1] || qNameMatch[5]) : pStr.split(/\s+/).pop();
          const type = qNameMatch ? qNameMatch[4] : 'String';
          const required = qNameMatch ? (qNameMatch[2] !== 'false') : true;
          const defaultValue = qNameMatch ? qNameMatch[3] : null;
          params.push({ kind: 'query', name: name.replace(/[^a-zA-Z0-9_]/g, ''), type: type, required: required, defaultValue: defaultValue });
        } else if (pStr.includes('@RequestHeader')) {
          const hNameMatch = pStr.match(/@RequestHeader(?:\((?:value\s*=\s*)?(?:name\s*=\s*)?"([^"]+)"\))?\s+([\w<>]+)\s+(\w+)/);
          const name = hNameMatch ? (hNameMatch[1] || hNameMatch[3]) : pStr.split(/\s+/).pop();
          params.push({ kind: 'header', name: name.replace(/[^a-zA-Z0-9_-]/g, ''), required: !pStr.includes('required = false') });
        } else if (pStr.includes('@RequestBody')) {
          const rbMatch = pStr.match(/@RequestBody(?:\([\s\S]*?\))?\s+(?:@[\w]+\s+)*([\w<>]+)\s+(\w+)/);
          if (rbMatch) requestBodyType = rbMatch[1];
        } else if (pStr.includes('MultipartFile')) {
          isMultipart = true;
          const mpMatch = pStr.match(/(?:@RequestParam\("([^"]+)"\)|@RequestPart\("([^"]+)"\))?\s*(?:List<)?MultipartFile(?:>)?\s+(\w+)/);
          const fName = mpMatch ? (mpMatch[1] || mpMatch[2] || mpMatch[3]) : 'file';
          multipartFields.push({ name: fName, type: 'MultipartFile' });
        }
      });

      // Construct full service paths
      classBasePaths.forEach(baseP => {
        let cleanBase = baseP.trim();
        if (cleanBase && !cleanBase.startsWith('/')) cleanBase = '/' + cleanBase;
        if (cleanBase.endsWith('/')) cleanBase = cleanBase.slice(0, -1);

        let cleanMethodP = methodPath.trim();
        if (cleanMethodP && !cleanMethodP.startsWith('/')) cleanMethodP = '/' + cleanMethodP;
        if (cleanMethodP.endsWith('/') && cleanMethodP.length > 1) cleanMethodP = cleanMethodP.slice(0, -1);

        let fullServicePath = `${cleanBase}${cleanMethodP}`;
        if (!fullServicePath.startsWith('/')) fullServicePath = '/' + fullServicePath;
        fullServicePath = fullServicePath.replace(/\/+/g, '/');
        if (fullServicePath.length > 1 && fullServicePath.endsWith('/')) fullServicePath = fullServicePath.slice(0, -1);

        // Resolve Gateway path
        let gatewayPath = fullServicePath;
        let routeId = 'direct';

        // Gateway routing resolution
        if (serviceName === 'course-service') {
          if (fullServicePath.startsWith('/api/v1/admin/banners')) routeId = 'courseservice-banners-admin';
          else if (fullServicePath.startsWith('/api/v1/banners')) routeId = 'courseservice-banners-public';
          else if (fullServicePath.startsWith('/api/v1/courses')) routeId = 'courseservice-courses';
          else if (fullServicePath.startsWith('/api/v1/sections')) routeId = 'courseservice-sections';
          else if (fullServicePath.startsWith('/api/v1/assignments')) routeId = 'courseservice-assignments';
          else if (fullServicePath.startsWith('/api/v1/quizzes')) routeId = 'courseservice-quizzes';
          else if (fullServicePath.startsWith('/api/v1/live-classes')) routeId = 'courseservice-live-classes';
          else if (fullServicePath.startsWith('/api/v1/enrollments')) routeId = 'courseservice-enrollments';
          else if (fullServicePath.startsWith('/api/v1/dashboard')) routeId = 'courseservice-dashboard';
          else if (fullServicePath.startsWith('/api/v1/progress')) routeId = 'courseservice-progress';
          else if (fullServicePath.startsWith('/api/v1/certificates')) routeId = 'courseservice-certificates';
          else if (fullServicePath.startsWith('/api/v1/upload')) routeId = 'courseservice-upload';
        } else if (serviceName === 'user-service') {
          if (fullServicePath.startsWith('/api/v1/auth/otp/resend')) routeId = 'userservice-otp-resend';
          else if (fullServicePath.startsWith('/api/v1/auth')) routeId = 'userservice-auth';
          else if (fullServicePath.startsWith('/api/v1/admin/instructors')) routeId = 'userservice-admin-instructors';
          else if (fullServicePath.startsWith('/api/v1/instructors/applications') || fullServicePath.startsWith('/api/v1/instructors/subjects')) routeId = 'userservice-instructors-applications';
          else if (fullServicePath.startsWith('/api/v1/instructors/profile')) routeId = 'userservice-instructors-profile';
          else if (fullServicePath.startsWith('/api/v1/users/me/sessions')) routeId = 'userservice-sessions';
          else if (fullServicePath.startsWith('/api/v1/users')) routeId = 'userservice-users';
        } else if (serviceName === 'admin-service') {
          if (fullServicePath.startsWith('/api/v1/public')) routeId = 'adminservice-public';
          else if (fullServicePath.startsWith('/api/v1/admin')) routeId = 'adminservice';
        } else if (serviceName === 'instructor-service') {
          routeId = 'instructorservice-specific';
        } else if (serviceName === 'cart-service') {
          routeId = 'cartservice';
        } else if (serviceName === 'coupon-service') {
          routeId = 'couponservice';
        } else if (serviceName === 'order-service') {
          routeId = 'orderservice';
        } else if (serviceName === 'payment-service') {
          if (fullServicePath.startsWith('/test')) routeId = 'paymentservice-test';
          else routeId = 'paymentservice';
        } else if (serviceName === 'review-service') {
          if (fullServicePath.startsWith('/api/v1/admin/reviews')) routeId = 'reviewservice-admin';
          else routeId = 'reviewservice';
        } else if (serviceName === 'wishlist-service') {
          routeId = 'wishlistservice';
        } else if (serviceName === 'notification-service') {
          if (fullServicePath.startsWith('/api/v1/admin/broadcast') || fullServicePath.startsWith('/api/v1/admin/reprocess-dlq')) routeId = 'notificationservice-admin';
          else if (fullServicePath.startsWith('/api/v1/users/me/')) routeId = 'notificationservice-user-notifications';
          else if (fullServicePath.startsWith('/api/v1/device-tokens')) routeId = 'notificationservice-devicetokens';
          else if (fullServicePath.startsWith('/api/v1/push')) routeId = 'notificationservice-push';
          else if (fullServicePath.startsWith('/api/v1/live-class')) routeId = 'notificationservice-liveclass';
          else if (fullServicePath.startsWith('/api/v1/system')) routeId = 'notificationservice-system';
          else if (fullServicePath.startsWith('/api/v1/templates')) routeId = 'notificationservice-templates';
          else if (fullServicePath.startsWith('/api/v1/preferences')) routeId = 'notificationservice-preferences';
          else if (fullServicePath.startsWith('/api/v1/security')) routeId = 'notificationservice-security';
          else routeId = 'notificationservice';
        } else if (serviceName === 'api-gateway') {
          routeId = 'apigateway-internal';
        }

        allEndpoints.push({
          service: serviceName,
          controller: controllerName,
          methodName: methodName,
          httpMethod: httpMethod,
          servicePath: fullServicePath,
          gatewayPath: gatewayPath,
          gatewayRouteId: routeId,
          preAuthorize: preAuth,
          returnType: returnType,
          isMultipart: isMultipart,
          multipartFields: multipartFields,
          requestBodyType: requestBodyType,
          params: params
        });
      });
    }
  });
});

console.log(`Discovered ${controllerSummary.length} controllers across 12 services.`);
console.log(`Extracted ${allEndpoints.length} total endpoint mappings.`);

// Save raw endpoint inventory
const invOut = path.join(ROOT_DIR, 'scripts', 'comprehensive_endpoint_inventory.json');
fs.writeFileSync(invOut, JSON.stringify(allEndpoints, null, 2), 'utf8');
console.log(`Saved endpoint inventory to ${invOut}`);

