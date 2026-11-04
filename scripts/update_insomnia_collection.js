const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { generateSampleBody } = require('./generate_dto_body');

const ROOT_DIR = path.resolve(__dirname, '..');
const apiInventoryPath = path.join(ROOT_DIR, 'docs', 'api-audit', 'api_inventory.json');
const endpoints = JSON.parse(fs.readFileSync(apiInventoryPath, 'utf8'));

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

// 1. Fetch live admin token to populate into environment
let liveAdminToken = '';
let liveRefreshToken = '';
const testResPath = path.join(ROOT_DIR, 'docs', 'api-audit', 'test_execution_results.json');
if (fs.existsSync(testResPath)) {
  const tr = JSON.parse(fs.readFileSync(testResPath, 'utf8'));
  // if available
}

// Read current DBs
let workspaces = readNeDb('insomnia.Workspace.db');
let projects = readNeDb('insomnia.Project.db');
let environments = readNeDb('insomnia.Environment.db');
let requestGroups = readNeDb('insomnia.RequestGroup.db');
let requests = readNeDb('insomnia.Request.db');

// Backup current files
const backupDir = path.join(ROOT_DIR, 'docs', 'api-audit', 'insomnia_backup');
if (!fs.existsSync(backupDir)) fs.mkdirSync(backupDir, { recursive: true });
['insomnia.Workspace.db', 'insomnia.Project.db', 'insomnia.Environment.db', 'insomnia.RequestGroup.db', 'insomnia.Request.db'].forEach(f => {
  const src = path.join(insomniaDir, f);
  if (fs.existsSync(src)) {
    fs.copyFileSync(src, path.join(backupDir, f));
  }
});
console.log('Backed up existing Insomnia database to:', backupDir);

// 2. Update Workspace & Project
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

// 3. Update Environment
let env = environments.find(e => e.parentId === targetWsId);
if (env) {
  env.name = 'Base Environment';
  env.data = {
    baseUrl: 'http://localhost:8080',
    gatewayPort: '8080',
    environment: 'local',
    accessToken: env.data?.accessToken || '',
    refreshToken: env.data?.refreshToken || ''
  };
  env.modified = Date.now();
}

// 4. Create Standard Numbered Top-Level Folders
const FOLDER_NAMES = [
  '00 - Environment & Authentication',
  '01 - API Gateway',
  '02 - User Service',
  '03 - Admin Service',
  '04 - Course Service',
  '05 - Instructor Service',
  '06 - Cart Service',
  '07 - Coupon Service',
  '08 - Order Service',
  '09 - Payment Service',
  '10 - Review Service',
  '11 - Wishlist Service',
  '12 - Notification Service',
  '13 - End-to-End Business Flows',
  '99 - Negative & Validation Tests'
];

const folderMap = {};
FOLDER_NAMES.forEach((fname, index) => {
  let existing = requestGroups.find(g => g.parentId === targetWsId && g.name === fname);
  if (!existing) {
    const newId = `fld_std_${crypto.createHash('md5').update(targetWsId + fname).digest('hex').substring(0, 24)}`;
    existing = {
      _id: newId,
      type: 'RequestGroup',
      parentId: targetWsId,
      modified: Date.now(),
      created: Date.now(),
      name: fname,
      description: `Audited APIs for ${fname}`,
      environment: {},
      metaSortKey: -(index * 1000),
      preRequestScript: '',
      afterResponseScript: '',
      authentication: {},
      konnectRouteId: null
    };
    requestGroups.push(existing);
  }
  folderMap[fname] = existing._id;
});

// Helper: map service name to standard folder
function getFolderForService(service) {
  switch (service) {
    case 'api-gateway': return folderMap['01 - API Gateway'];
    case 'user-service': return folderMap['02 - User Service'];
    case 'admin-service': return folderMap['03 - Admin Service'];
    case 'course-service': return folderMap['04 - Course Service'];
    case 'instructor-service': return folderMap['05 - Instructor Service'];
    case 'cart-service': return folderMap['06 - Cart Service'];
    case 'coupon-service': return folderMap['07 - Coupon Service'];
    case 'order-service': return folderMap['08 - Order Service'];
    case 'payment-service': return folderMap['09 - Payment Service'];
    case 'review-service': return folderMap['10 - Review Service'];
    case 'wishlist-service': return folderMap['11 - Wishlist Service'];
    case 'notification-service': return folderMap['12 - Notification Service'];
    default: return folderMap['01 - API Gateway'];
  }
}

// 5. Update existing requests under target workspace
function cleanRequestUrl(url) {
  if (!url) return '{{ _.baseUrl }}';
  // replace explicit host:port or old variable with {{ _.baseUrl }}
  let clean = url.replace(/https?:\/\/[^\/]+/, '{{ _.baseUrl }}')
                 .replace(/\{\{\s*base_url\s*\}\}/g, '{{ _.baseUrl }}')
                 .replace(/\{\{\s*_\.baseUrl\s*\}\}/g, '{{ _.baseUrl }}');
  if (!clean.startsWith('{{ _.baseUrl }}')) {
    clean = '{{ _.baseUrl }}' + (clean.startsWith('/') ? '' : '/') + clean;
  }
  return clean;
}

let existingUpdated = 0;
const processedUrls = new Set();

requests.forEach(r => {
  // Check if request belongs to target workspace
  let isUnderWs = r.parentId === targetWsId;
  let p = requestGroups.find(g => g._id === r.parentId);
  while (p && !isUnderWs) {
    if (p.parentId === targetWsId) isUnderWs = true;
    p = requestGroups.find(g => g._id === p.parentId);
  }

  if (isUnderWs) {
    r.url = cleanRequestUrl(r.url);
    if (r.authentication && r.authentication.type === 'bearer') {
      r.authentication.token = '{{ _.accessToken }}';
    }
    // ensure headers
    r.headers = r.headers || [];
    if (!r.headers.some(h => h.name.toLowerCase() === 'authorization')) {
      r.headers.push({ name: 'Authorization', value: 'Bearer {{ _.accessToken }}' });
    }
    r.modified = Date.now();
    existingUpdated++;

    const normKey = `${r.method}:${cleanRequestUrl(r.url).replace(/\{[^}]+\}/g, '').split('?')[0]}`;
    processedUrls.add(normKey);
  }
});
console.log(`Updated ${existingUpdated} existing requests to use {{ _.baseUrl }} and {{ _.accessToken }}`);

// 6. Generate New Requests for all Audited Endpoints not yet in Insomnia
let addedCount = 0;
for (const ep of endpoints) {
  const normKey = `${ep.httpMethod}:{{ _.baseUrl }}${ep.gatewayPath.replace(/\{[^}]+\}/g, '')}`;
  if (processedUrls.has(normKey)) {
    continue; // already exists
  }
  processedUrls.add(normKey);

  const folderId = getFolderForService(ep.service);
  const reqId = `req_aud_${crypto.createHash('md5').update(ep.service + ep.httpMethod + ep.gatewayPath).digest('hex').substring(0, 24)}`;

  // Construct URL with parameters
  let reqUrl = `{{ _.baseUrl }}${ep.gatewayPath}`;
  const queryParams = (ep.params || []).filter(p => p.kind === 'query').map(p => ({
    name: p.name,
    value: p.defaultValue || (p.type === 'Integer' ? '0' : '1'),
    disabled: !p.required
  }));

  const pathParams = (ep.params || []).filter(p => p.kind === 'path').map(p => ({
    name: p.name,
    value: p.type === 'Long' || p.type === 'Integer' ? '1' : 'sample-id'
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

  const reqDoc = {
    _id: reqId,
    type: 'Request',
    parentId: folderId,
    modified: Date.now(),
    created: Date.now(),
    url: reqUrl,
    name: `${ep.methodName} (${ep.httpMethod})`,
    description: `Audited from ${ep.controller}.${ep.methodName} (${ep.service})`,
    method: ep.httpMethod,
    body: body,
    parameters: queryParams,
    headers: [
      { name: 'Content-Type', value: ep.isMultipart ? 'multipart/form-data' : 'application/json' },
      { name: 'Authorization', value: 'Bearer {{ _.accessToken }}' }
    ],
    authentication: {
      type: 'bearer',
      token: '{{ _.accessToken }}'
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

// 7. Write updated NeDB back to AppData
writeNeDb('insomnia.Workspace.db', workspaces);
writeNeDb('insomnia.Project.db', projects);
writeNeDb('insomnia.Environment.db', environments);
writeNeDb('insomnia.RequestGroup.db', requestGroups);
writeNeDb('insomnia.Request.db', requests);
console.log('Successfully wrote updated NeDB databases to Insomnia AppData!');

// 8. Generate standard Insomnia Export v4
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

const rootExportPath = path.join(ROOT_DIR, 'lms-insomnia-collection.json');
const docsExportPath = path.join(ROOT_DIR, 'docs', 'api-audit', 'lms-insomnia-collection.json');

fs.writeFileSync(rootExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(docsExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
console.log(`Exported standard Insomnia v4 collection to:\n- ${rootExportPath}\n- ${docsExportPath}`);
console.log(`Total exported resources: ${exportResources.length}`);

