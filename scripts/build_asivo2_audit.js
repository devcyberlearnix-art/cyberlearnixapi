const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { generateSampleBody } = require('./generate_dto_body');

const ROOT_DIR = path.resolve(__dirname, '..');
const DOCS_DIR = path.join(ROOT_DIR, 'docs', 'asivo-2', 'api-contract-audit');
if (!fs.existsSync(DOCS_DIR)) fs.mkdirSync(DOCS_DIR, { recursive: true });

// Load audited backend inventory
const backendInventory = JSON.parse(fs.readFileSync(path.join(ROOT_DIR, 'docs', 'api-audit', 'api_inventory.json'), 'utf8'));

// Load frontend endpoints
const frontendEndpoints = JSON.parse(fs.readFileSync(path.join(DOCS_DIR, 'frontend_endpoints.json'), 'utf8'));

console.log(`Backend Endpoints: ${backendInventory.length}`);
console.log(`Frontend Unique Endpoints: ${frontendEndpoints.length}`);

// Insomnia Database Directory
const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const readNeDb = (file) => {
  const p = path.join(insomniaDir, file);
  if (!fs.existsSync(p)) return [];
  return fs.readFileSync(p, 'utf8').split('\n').filter(Boolean).map(l => {
    try { return JSON.parse(l); } catch (e) { return null; }
  }).filter(Boolean);
};

const writeNeDb = (file, docs) => {
  const p = path.join(insomniaDir, file);
  const content = docs.map(d => JSON.stringify(d)).join('\n') + '\n';
  fs.writeFileSync(p, content, 'utf8');
};

const targetWsId = 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9';

// Live Tokens obtained from our verification
const LIVE_TOKENS = {
  adminToken: "eyJhbGciOiJIUzM4NCJ9.eyJyb2xlIjoiTUFJTl9BRE1JTiIsImFkbWluVHlwZSI6Ik1BSU5fQURNSU4iLCJhc3NpZ25lZFNlcnZpY2UiOiJBTEwiLCJ0eXBlIjoiYWNjZXNzIiwidXNlcklkIjoiZmQxYmI2OWYtNGZiMC00NjdmLThmMTktYThhZmFmZWRiY2RkIiwiZW1haWwiOiJkZXYuY3liZXJsZWFybml4QGdtYWlsLmNvbSIsInN1YiI6ImZkMWJiNjlmLTRmYjAtNDY3Zi04ZjE5LWE4YWZhZmVkYmNkZCIsImlhdCI6MTc5MzgxNzA2OSwiZXhwIjoxNzkzODE3OTY5LCJqdGkiOiI0MjNmNjNjMi0wNWUzLTRiNTYtOWZlNS1lZjc0ZjMxYTkzZGEiLCJpc3MiOiJjeWJlcmxlYXJuaXgiLCJhdWQiOlsiY3liZXJsZWFybml4LWNsaWVudHMiXX0.4IBhuGGJY_q-WLA2KzvIj8XvHZnwOw-v5zLOVMBfx9MLugKlOqMVVPgSVEZ2mncs",
  instructorToken: "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiSU5TVFJVQ1RPUiIsImFkbWluVHlwZSI6Ik5PTkUiLCJhc3NpZ25lZFNlcnZpY2UiOiJOT05FIiwidHlwZSI6ImFjY2VzcyIsInVzZXJJZCI6IjRlZDk4ZDVhLTg0N2UtNWQzYy1hMDkyLTJlMTk5NjdhNDVlMCIsImVtYWlsIjoiaW5zdHJ1Y3RvcjA0QGN5YmVybGVhcm5peC50ZXN0Iiwic3ViIjoiNGVkOThkNWEtODQ3ZS01ZDNjLWEwOTItMmUxOTk2N2E0NWUwIiwiaWF0IjoxNzkzODE3OTY5LCJleHAiOjE3OTM4MjE1NjksImp0aSI6IjM3YmI2MTM5LTM3ZTctNDhjZi1hMmEzLTNiODdmMTI4NDdlYSIsImlzcyI6ImN5YmVybGVhcm5peCIsImF1ZCI6ImN5YmVybGVhcm5peC1jbGllbnRzIn0.Jei2Id9GrxRTYweawLey-EXipwYfTuYE6v2Fxl2odtA",
  studentToken: "eyJhbGciOiJIUzI1NiJ9.eyJyb2xlIjoiU1RVREVOVCIsImFkbWluVHlwZSI6Ik5PTkUiLCJhc3NpZ25lZFNlcnZpY2UiOiJOT05FIiwidHlwZSI6ImFjY2VzcyIsInVzZXJJZCI6IjY2ZjhkMmU0LTU1N2EtNGQ3Zi1iNWYyLWMxODJkNWIzZWU3YiIsImVtYWlsIjoiYXVkaXRfMTc5MzgxNzE2NTIwOUBjeWJlcmxlYXJuaXgudGVzdCIsInN1YiI6IjY2ZjhkMmU0LTU1N2EtNGQ3Zi1iNWYyLWMxODJkNWIzZWU3YiIsImlhdCI6MTc5MzgxNzIzOSwiZXhwIjoxNzkzODIwODM5LCJqdGkiOiJmNjc3ZWIyMS1mNWY0LTQ1NjEtYjZhNC1iOGY1YzVlMmI3NzgiLCJpc3MiOiJjeWJlcmxlYXJuaXgiLCJhdWQiOiJjeWJlcmxlYXJuaXgtY2xpZW50cyJ9.iMOyErsTkpLzDc5nDjGpOgK2fg2fFPPA-95uyTFmNvs",
  testStudentId: "66f8d2e4-557a-4d7f-b5f2-c182d5b3ee7b",
  testInstructorId: "4ed98d5a-847e-5d3c-a092-2e19967a45e0",
  testCourseId: "400",
  testSectionId: "1",
  testLectureId: "1",
  testCartItemId: "1",
  testOrderId: "8958a4ac-ed4a-4e07-ae1b-f2f1c00bdbaf",
  testPaymentId: "129",
  testReviewId: "1",
  testCouponCode: "WELCOME25"
};

// 1. Update Workspace and Environment
let workspaces = readNeDb('insomnia.Workspace.db');
let projects = readNeDb('insomnia.Project.db');
let environments = readNeDb('insomnia.Environment.db');
let requestGroups = readNeDb('insomnia.RequestGroup.db');
let requests = readNeDb('insomnia.Request.db');

let ws = workspaces.find(w => w._id === targetWsId);
if (ws) {
  ws.name = 'lms';
  ws.modified = Date.now();
}

let proj = projects.find(p => p._id === ws?.parentId);
if (proj) {
  proj.name = 'lms';
  proj.modified = Date.now();
}

let env = environments.find(e => e.parentId === targetWsId);
if (env) {
  env.name = 'Base Environment';
  env.data = {
    baseUrl: "http://localhost:8080",
    accessToken: "{{ _.adminToken }}",
    refreshToken: "",
    adminToken: LIVE_TOKENS.adminToken,
    instructorToken: LIVE_TOKENS.instructorToken,
    studentToken: LIVE_TOKENS.studentToken,
    testStudentId: LIVE_TOKENS.testStudentId,
    testInstructorId: LIVE_TOKENS.testInstructorId,
    testCourseId: LIVE_TOKENS.testCourseId,
    testSectionId: LIVE_TOKENS.testSectionId,
    testLectureId: LIVE_TOKENS.testLectureId,
    testCartItemId: LIVE_TOKENS.testCartItemId,
    testOrderId: LIVE_TOKENS.testOrderId,
    testPaymentId: LIVE_TOKENS.testPaymentId,
    testReviewId: LIVE_TOKENS.testReviewId,
    testCouponCode: LIVE_TOKENS.testCouponCode
  };
  env.modified = Date.now();
}

// 2. Define the exact 23-Folder Structure required in Phase 4
const TARGET_FOLDERS = [
  '00 - Health and Gateway',
  '01 - Authentication',
  '02 - User Management',
  '03 - Admin Management',
  '04 - Course Management',
  '05 - Course Sections and Lectures',
  '06 - Student Dashboard',
  '07 - Student Enrollment and Progress',
  '08 - Instructor Management',
  '09 - Cart',
  '10 - Coupons',
  '11 - Orders',
  '12 - Payments',
  '13 - Reviews',
  '14 - Notifications',
  '15 - Wishlist',
  '16 - CMS and Website Management',
  '17 - Live Classes',
  '18 - Quizzes',
  '19 - Assignments',
  '20 - Certificates',
  '21 - Reports and Analytics',
  '22 - Other Verified APIs',
  '99 - Negative and Authorization Tests'
];

const folderIdMap = {};
TARGET_FOLDERS.forEach((folderName, index) => {
  let existing = requestGroups.find(g => g.parentId === targetWsId && g.name === folderName);
  if (!existing) {
    const fId = `fld_${crypto.createHash('md5').update(targetWsId + folderName).digest('hex').substring(0, 24)}`;
    existing = {
      _id: fId,
      type: 'RequestGroup',
      parentId: targetWsId,
      modified: Date.now(),
      created: Date.now(),
      name: folderName,
      description: `Domain folder for ${folderName}`,
      environment: {},
      metaSortKey: -(index * 1000),
      preRequestScript: '',
      afterResponseScript: '',
      authentication: {},
      konnectRouteId: null
    };
    requestGroups.push(existing);
  }
  folderIdMap[folderName] = existing._id;
});

// Subfolders for 01 - Authentication
const AUTH_SUBFOLDERS = ['Register', 'Email OTP', 'Login', 'Refresh Token', 'Logout', 'Password Management'];
const authSubfolderIds = {};
AUTH_SUBFOLDERS.forEach((subName, sIdx) => {
  let existing = requestGroups.find(g => g.parentId === folderIdMap['01 - Authentication'] && g.name === subName);
  if (!existing) {
    const subId = `fld_${crypto.createHash('md5').update(folderIdMap['01 - Authentication'] + subName).digest('hex').substring(0, 24)}`;
    existing = {
      _id: subId,
      type: 'RequestGroup',
      parentId: folderIdMap['01 - Authentication'],
      modified: Date.now(),
      created: Date.now(),
      name: subName,
      description: `Auth subflow: ${subName}`,
      environment: {},
      metaSortKey: -(sIdx * 100),
      preRequestScript: '',
      afterResponseScript: '',
      authentication: {},
      konnectRouteId: null
    };
    requestGroups.push(existing);
  }
  authSubfolderIds[subName] = existing._id;
});

// Domain Mapping Function: Maps an audited endpoint or existing request to target domain folder
function mapEndpointToFolder(method, pathStr, service) {
  const p = pathStr.toLowerCase();
  
  if (p.includes('/actuator') || p.includes('/health') || p.startsWith('/api/sessions')) {
    return folderIdMap['00 - Health and Gateway'];
  }
  
  // Auth subflows
  if (p.includes('/auth/register')) return authSubfolderIds['Register'];
  if (p.includes('/auth/verify-email') || p.includes('/otp/verify') || p.includes('/auth/register/resend-otp')) return authSubfolderIds['Email OTP'];
  if (p.includes('/auth/login') || p.includes('/admin/login')) return authSubfolderIds['Login'];
  if (p.includes('/auth/refresh') || p.includes('/token/refresh')) return authSubfolderIds['Refresh Token'];
  if (p.includes('/auth/logout') || p.includes('/admin/logout')) return authSubfolderIds['Logout'];
  if (p.includes('/password') || p.includes('/forgot-password') || p.includes('/reset-password')) return authSubfolderIds['Password Management'];
  if (p.includes('/auth/')) return folderIdMap['01 - Authentication'];
  
  // Cart
  if (p.includes('/cart')) return folderIdMap['09 - Cart'];
  
  // Coupons
  if (p.includes('/coupons')) return folderIdMap['10 - Coupons'];
  
  // Orders
  if (p.includes('/orders')) return folderIdMap['11 - Orders'];
  
  // Payments
  if (p.includes('/payments') || p.startsWith('/test/courses')) return folderIdMap['12 - Payments'];
  
  // Reviews
  if (p.includes('/reviews')) return folderIdMap['13 - Reviews'];
  
  // Wishlist
  if (p.includes('/wishlist')) return folderIdMap['15 - Wishlist'];
  
  // Notifications
  if (p.includes('/notifications') || p.includes('/broadcast')) return folderIdMap['14 - Notifications'];
  
  // Progress & Enrollment
  if (p.includes('/progress') || p.includes('/enrollments') || p.includes('/my-learning')) return folderIdMap['07 - Student Enrollment and Progress'];
  
  // Student Dashboard
  if (p.includes('/student/dashboard') || p.includes('/students/me')) return folderIdMap['06 - Student Dashboard'];
  
  // Instructors
  if (p.includes('/instructors')) return folderIdMap['08 - Instructor Management'];
  
  // Live classes, quizzes, assignments, certificates
  if (p.includes('/live-class') || p.includes('/liveclass')) return folderIdMap['17 - Live Classes'];
  if (p.includes('/quizzes') || p.includes('/quiz')) return folderIdMap['18 - Quizzes'];
  if (p.includes('/assignments') || p.includes('/assignment')) return folderIdMap['19 - Assignments'];
  if (p.includes('/certificates') || p.includes('/certificate')) return folderIdMap['20 - Certificates'];
  
  // Reports
  if (p.includes('/reports') || p.includes('/analytics')) return folderIdMap['21 - Reports and Analytics'];
  
  // Sections & Lectures
  if (p.includes('/sections') || p.includes('/lectures')) return folderIdMap['05 - Course Sections and Lectures'];
  
  // Banners & CMS
  if (p.includes('/banners') || p.includes('/cms') || p.includes('/site-settings')) return folderIdMap['16 - CMS and Website Management'];
  
  // Admin Management
  if (p.includes('/admin/')) return folderIdMap['03 - Admin Management'];
  
  // User Management
  if (p.includes('/users')) return folderIdMap['02 - User Management'];
  
  // Course Management
  if (p.includes('/courses')) return folderIdMap['04 - Course Management'];
  
  return folderIdMap['22 - Other Verified APIs'];
}

// Update existing Insomnia requests
function cleanUrl(u) {
  if (!u) return '{{ _.baseUrl }}';
  let c = u.replace(/https?:\/\/[^\/]+/, '{{ _.baseUrl }}')
           .replace(/\{\{\s*base_url\s*\}\}/g, '{{ _.baseUrl }}')
           .replace(/\{\{\s*_\.baseUrl\s*\}\}/g, '{{ _.baseUrl }}');
  if (!c.startsWith('{{ _.baseUrl }}')) {
    c = '{{ _.baseUrl }}' + (c.startsWith('/') ? '' : '/') + c;
  }
  return c;
}

const handledSignatures = new Set();
let existingUpdated = 0;

requests.forEach(r => {
  let isUnderWs = r.parentId === targetWsId;
  let p = requestGroups.find(g => g._id === r.parentId);
  while (p && !isUnderWs) {
    if (p.parentId === targetWsId) isUnderWs = true;
    p = requestGroups.find(g => g._id === p.parentId);
  }

  if (isUnderWs) {
    r.url = cleanUrl(r.url);
    const assignedFolder = mapEndpointToFolder(r.method, r.url.replace('{{ _.baseUrl }}', ''));
    r.parentId = assignedFolder;
    r.headers = r.headers || [];
    
    // Authorization header
    if (!r.headers.some(h => h.name.toLowerCase() === 'authorization')) {
      r.headers.push({ name: 'Authorization', value: 'Bearer {{ _.accessToken }}' });
    }
    if (r.authentication && r.authentication.type === 'bearer') {
      r.authentication.token = '{{ _.accessToken }}';
    }
    r.modified = Date.now();
    existingUpdated++;

    const sig = `${r.method}:${r.url.replace(/\{[^}]+\}/g, '').split('?')[0]}`;
    handledSignatures.add(sig);
  }
});

console.log(`Re-organized and standardized ${existingUpdated} existing requests into domain folders.`);

// Generate New Insomnia Requests for Audited Backend Endpoints not yet present
let addedCount = 0;
for (const ep of backendInventory) {
  const gatewayPath = ep.gatewayPath;
  const sig = `${ep.httpMethod}:{{ _.baseUrl }}${gatewayPath.replace(/\{[^}]+\}/g, '').split('?')[0]}`;
  if (handledSignatures.has(sig)) continue;
  handledSignatures.add(sig);

  const folderId = mapEndpointToFolder(ep.httpMethod, gatewayPath, ep.service);
  const reqId = `req_${crypto.createHash('md5').update(ep.service + ep.httpMethod + gatewayPath).digest('hex').substring(0, 24)}`;

  // Query and path parameters
  const queryParams = (ep.params || []).filter(p => p.kind === 'query').map(p => ({
    name: p.name,
    value: p.defaultValue || (p.type === 'Integer' ? '0' : '1'),
    disabled: !p.required
  }));

  const pathParams = (ep.params || []).filter(p => p.kind === 'path').map(p => ({
    name: p.name,
    value: p.name.includes('course') ? '{{ _.testCourseId }}' : (p.name.includes('order') ? '{{ _.testOrderId }}' : (p.name.includes('instructor') ? '{{ _.testInstructorId }}' : '1'))
  }));

  // Body construction
  let body = {};
  if (ep.isMultipart) {
    body = {
      mimeType: 'multipart/form-data',
      params: (ep.multipartFields || []).map(f => ({
        name: f.name,
        type: f.type.includes('MultipartFile') ? 'file' : 'text',
        value: f.type.includes('MultipartFile') ? '' : 'sample_value'
      }))
    };
  } else if (['POST', 'PUT', 'PATCH'].includes(ep.httpMethod)) {
    const sampleJson = generateSampleBody(ep.dtoDetails);
    body = {
      mimeType: 'application/json',
      text: JSON.stringify(sampleJson, null, 2)
    };
  }

  // Token assignment based on role requirement
  let tokenVar = '{{ _.accessToken }}';
  if (ep.preAuthorize) {
    if (ep.preAuthorize.includes('ADMIN')) tokenVar = '{{ _.adminToken }}';
    else if (ep.preAuthorize.includes('INSTRUCTOR')) tokenVar = '{{ _.instructorToken }}';
    else if (ep.preAuthorize.includes('STUDENT')) tokenVar = '{{ _.studentToken }}';
  }

  const reqDoc = {
    _id: reqId,
    type: 'Request',
    parentId: folderId,
    modified: Date.now(),
    created: Date.now(),
    url: `{{ _.baseUrl }}${gatewayPath}`,
    name: `${ep.methodName} [${ep.httpMethod}]`,
    description: `Audited from ${ep.controller}.${ep.methodName} (${ep.service})`,
    method: ep.httpMethod,
    body: body,
    parameters: queryParams,
    headers: [
      { name: 'Content-Type', value: ep.isMultipart ? 'multipart/form-data' : 'application/json' },
      { name: 'Authorization', value: `Bearer ${tokenVar}` }
    ],
    authentication: {
      type: 'bearer',
      token: tokenVar
    },
    metaSortKey: -(Date.now() % 1000000000),
    isPrivate: false,
    pathParameters: pathParams,
    settingStoreCookies: true,
    settingSendCookies: true,
    settingDisableRenderRequestBody: false,
    settingEncodeUrl: true,
    settingRebuildPath: true,
    settingFollowRedirects: 'global'
  };

  requests.push(reqDoc);
  addedCount++;
}

console.log(`Added ${addedCount} newly audited requests to Insomnia.`);

// 3. Write Updated NeDB files back to AppData
writeNeDb('insomnia.Workspace.db', workspaces);
writeNeDb('insomnia.Project.db', projects);
writeNeDb('insomnia.Environment.db', environments);
writeNeDb('insomnia.RequestGroup.db', requestGroups);
writeNeDb('insomnia.Request.db', requests);

console.log('Successfully updated Insomnia NeDB database in %APPDATA%\\Insomnia.');

// 4. Export standard Insomnia collection schema version 4
const targetGroupIds = new Set(requestGroups.filter(g => g.parentId === targetWsId).map(g => g._id));
let more = true;
while (more) {
  more = false;
  requestGroups.forEach(g => {
    if (targetGroupIds.has(g.parentId) && !targetGroupIds.has(g._id)) {
      targetGroupIds.add(g._id);
      more = true;
    }
  });
}

const exportResources = [
  ws,
  env,
  ...requestGroups.filter(g => g.parentId === targetWsId || targetGroupIds.has(g._id)),
  ...requests.filter(r => r.parentId === targetWsId || targetGroupIds.has(r.parentId))
];

const exportDoc = {
  _type: 'export',
  __export_format: 4,
  __export_date: new Date().toISOString(),
  __export_source: 'insomnia.desktop.app:v9.3.3',
  resources: exportResources
};

const rootExportPath = path.join(ROOT_DIR, 'lms_insomnia_export.json');
const docsExportPath = path.join(DOCS_DIR, 'lms_insomnia_export.json');
const rootLegacyExportPath = path.join(ROOT_DIR, 'lms-insomnia-collection.json');

fs.writeFileSync(rootExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(docsExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(rootLegacyExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');

console.log(`Generated Insomnia Collection Export:\n- ${rootExportPath}\n- ${docsExportPath}`);
console.log(`Total Resources in Export: ${exportResources.length}`);

