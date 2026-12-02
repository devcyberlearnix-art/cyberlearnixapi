const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { generateSampleBody } = require('./generate_dto_body');

const ROOT_DIR = path.resolve(__dirname, '..');
const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const backupDir = path.join(ROOT_DIR, 'docs', 'api-audit', 'insomnia_backup');

const targetWsId = 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9';
const rootFolderId = 'fld_fae81826ab4a4245918eb9015b97ac2a'; // 'CyberLearnix LMS - Complete API Collection'

console.log('Loading backup data and API inventory...');
const bRequests = fs.readFileSync(path.join(backupDir, 'insomnia.Request.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
const bFolders = fs.readFileSync(path.join(backupDir, 'insomnia.RequestGroup.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
const bWorkspaces = fs.readFileSync(path.join(backupDir, 'insomnia.Workspace.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
const apiInventory = JSON.parse(fs.readFileSync(path.join(ROOT_DIR, 'docs', 'api-audit', 'api_inventory.json'), 'utf8'));

// 1. Identify all folders in the LMS tree under wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9
const folderMap = new Map();
bFolders.forEach(f => folderMap.set(f._id, { ...f }));

// Ensure root folder exists and is attached to targetWsId
let rootFolder = folderMap.get(rootFolderId);
if (!rootFolder) {
  rootFolder = {
    _id: rootFolderId,
    type: 'RequestGroup',
    parentId: targetWsId,
    modified: Date.now(),
    created: Date.now(),
    name: 'CyberLearnix LMS - Complete API Collection',
    description: 'Complete Audited Microservices API Collection',
    environment: {},
    metaSortKey: -1000,
    preRequestScript: '',
    afterResponseScript: '',
    authentication: {},
    konnectRouteId: null
  };
  folderMap.set(rootFolderId, rootFolder);
} else {
  rootFolder.parentId = targetWsId;
}

// Map service folders under rootFolderId
const SERVICE_FOLDERS = [
  { key: 'user-service', name: 'User Service', subId: 'fld_23c9187be6474e34b37afbc8cbdccc4e' },
  { key: 'course-service', name: 'Course Service', subId: 'fld_e735a93dd99e49e1bd237fba103682a6' },
  { key: 'instructor-service', name: 'Instructor Service', subId: 'fld_3b6372021792421a8fd702de0e3697ef' },
  { key: 'cart-service', name: 'Cart Service', subId: 'fld_2512437a83aa49b1934b40dede95b6c5' },
  { key: 'coupon-service', name: 'Coupon Service', subId: 'fld_4206fcb7fb6e483f9bac143189f10080' },
  { key: 'order-service', name: 'Order Service', subId: 'fld_5210a1883d3b45c998f7ae04184ce5ae' },
  { key: 'payment-service', name: 'Payment Service', subId: 'fld_6d813510a4484649aa8e2ea9ca9d3567' },
  { key: 'review-service', name: 'Review Service', subId: 'fld_b9620c9602af4b34b8a667c668ac4d34' },
  { key: 'wishlist-service', name: 'Wishlist Service', subId: 'fld_1f7086bc70a94aa9a20cb74af807da5f' },
  { key: 'admin-service', name: 'Admin Service', subId: 'fld_23486db8b49f4f5fb5ae3b5186fc44f5' },
  { key: 'notification-service', name: 'Notification Service', subId: 'fld_80e2e92c80824188a0bf9e24194676a2' },
  { key: 'full-course', name: 'Full Course Lifecycle & Content', subId: 'fld_93dd4d4797794f9dbc0fe2d88f778dd9' }
];

SERVICE_FOLDERS.forEach((sf, idx) => {
  let f = folderMap.get(sf.subId);
  if (!f) {
    f = {
      _id: sf.subId,
      type: 'RequestGroup',
      parentId: rootFolderId,
      modified: Date.now(),
      created: Date.now(),
      name: sf.name,
      description: `APIs for ${sf.name}`,
      environment: {},
      metaSortKey: -(idx * 1000),
      preRequestScript: '',
      afterResponseScript: '',
      authentication: {},
      konnectRouteId: null
    };
    folderMap.set(sf.subId, f);
  } else {
    f.parentId = rootFolderId;
    f.name = sf.name; // clean name without hardcoded '(X APIs)'
  }
});

// Helper: clean URL to use {{ _.baseUrl }}
function cleanUrl(u) {
  if (!u) return '{{ _.baseUrl }}';
  let c = u.replace(/https?:\/\/[^\/]+/, '{{ _.baseUrl }}')
           .replace(/\{\{\s*base_url\s*\}\}/g, '{{ _.baseUrl }}')
           .replace(/\{\{\s*baseUrl\s*\}\}/g, '{{ _.baseUrl }}')
           .replace(/\{\{\s*_\.baseUrl\s*\}\}/g, '{{ _.baseUrl }}');
  if (!c.startsWith('{{ _.baseUrl }}')) {
    c = '{{ _.baseUrl }}' + (c.startsWith('/') ? '' : '/') + c;
  }
  return c;
}

// 2. Restore all original requests with original parentId
const requestMap = new Map();
const handledSignatures = new Set();

bRequests.forEach(r => {
  // If parentId belongs to one of our folders, restore it
  if (folderMap.has(r.parentId)) {
    const clone = { ...r };
    clone.url = cleanUrl(clone.url);
    if (!clone.headers) clone.headers = [];
    if (!clone.headers.some(h => h.name.toLowerCase() === 'authorization')) {
      clone.headers.push({ name: 'Authorization', value: 'Bearer {{ _.accessToken }}' });
    }
    if (clone.authentication && clone.authentication.type === 'bearer') {
      clone.authentication.token = '{{ _.accessToken }}';
    }
    requestMap.set(clone._id, clone);

    const sig = `${clone.method}:${clone.url.replace(/\{[^}]+\}/g, '').replace(/:\w+/g, '').split('?')[0]}`;
    handledSignatures.add(sig);
  }
});

console.log(`Restored ${requestMap.size} requests directly into their original folders.`);

// 3. Subfolder mapper for audited endpoints
function findOrCreateSubfolder(parentServiceFolderId, subfolderName) {
  for (const f of folderMap.values()) {
    if (f.parentId === parentServiceFolderId && f.name.toLowerCase().includes(subfolderName.toLowerCase())) {
      return f._id;
    }
  }
  // Create if missing
  const newId = `fld_sub_${crypto.createHash('md5').update(parentServiceFolderId + subfolderName).digest('hex').substring(0, 24)}`;
  const newFolder = {
    _id: newId,
    type: 'RequestGroup',
    parentId: parentServiceFolderId,
    modified: Date.now(),
    created: Date.now(),
    name: subfolderName,
    description: `Subflow: ${subfolderName}`,
    environment: {},
    metaSortKey: -(Date.now() % 1000000),
    preRequestScript: '',
    afterResponseScript: '',
    authentication: {},
    konnectRouteId: null
  };
  folderMap.set(newId, newFolder);
  return newId;
}

function resolveFolderForAuditedEndpoint(ep) {
  const p = ep.gatewayPath.toLowerCase();
  const service = ep.service;

  if (service === 'user-service') {
    const parentId = 'fld_23c9187be6474e34b37afbc8cbdccc4e';
    if (p.includes('/auth/')) return 'fld_3a08ebe9354a458da5c6d0479fed4b5e'; // Authentication
    if (p.includes('/profile') || p.includes('/users/me') || p.includes('/user/profile')) return 'fld_24c8a8685155498b8d265329aa5f8c56'; // Profile
    if (p.includes('/instructor')) return 'fld_efa7df08681b4fcdb11a50d58f557ecb'; // Instructor Application
    if (p.includes('/sessions')) return 'fld_f70f229b20d14f84924e5f305911b94b'; // Sessions
    return findOrCreateSubfolder(parentId, 'User Management');
  }

  if (service === 'admin-service') {
    const parentId = 'fld_23486db8b49f4f5fb5ae3b5186fc44f5';
    if (p.includes('/banners')) return 'fld_1ebc9faf32c44d27a30a8460a2c3abed'; // Banner APIs
    if (p.includes('/admin/users') || p.includes('/admin/instructors')) return 'fld_0a69fa51906242e7b6ed93e8825eacfd'; // User Management
    if (p.includes('/admin/courses')) return 'fld_c5e090997e1d4922929f66a55c0574e7'; // Course Management
    if (p.includes('/admin/orders')) return 'fld_588ddfb0749848068122b6a0f320968a'; // Order Management
    if (p.includes('/admin/reviews')) return 'fld_4ae3fcaed15e45859eb67e7e98750584'; // Review Management
    if (p.includes('/admin/me') || p.includes('/admin/login') || p.includes('/admin/register') || p.includes('/admin/change-password')) return 'fld_3eaed7ab6c83481f9dc08cd01c936c53'; // Admin Auth
    if (p.includes('/reports') || p.includes('/analytics') || p.includes('/site-settings')) return 'fld_d121c8d8127b48a3ab04d06b04983b1b'; // Reports & Settings
    return findOrCreateSubfolder(parentId, 'Platform Governance');
  }

  if (service === 'course-service') {
    const parentId = 'fld_e735a93dd99e49e1bd237fba103682a6';
    if (p.includes('/sections')) return 'fld_30857874f2fb44b48b33f7381a417f41'; // Section Management
    if (p.includes('/lectures')) return 'fld_83f6f6f8aa734eeca629e4c9cf392e02'; // Lecture Management
    if (p.includes('/preview')) return 'fld_c7287090f7a446dfb8976b0cc4e55312'; // Course Preview
    if (p.includes('/enrollment') || p.includes('/enroll')) return 'fld_a9efeab3ba814a1cbdf2c56fd90e72a7'; // Enrollment
    return 'fld_b29d152cf9cb4bb79a85e47f0e6d64e1'; // Course CRUD
  }

  if (service === 'cart-service') return 'fld_2512437a83aa49b1934b40dede95b6c5';
  if (service === 'coupon-service') return 'fld_4206fcb7fb6e483f9bac143189f10080';
  if (service === 'order-service') return 'fld_5210a1883d3b45c998f7ae04184ce5ae';

  if (service === 'payment-service') {
    const parentId = 'fld_6d813510a4484649aa8e2ea9ca9d3567';
    if (p.includes('/test')) return 'fld_5f66201ca6cb478fa194e19f8f36c784';
    return 'fld_a2526806ca964a33bbd024383aa0a6e6'; // Payment Operations
  }

  if (service === 'review-service') {
    if (p.includes('/admin/')) return 'fld_b76ac5ef6db74ac3930ce029ea4ba6a0'; // Admin Reviews
    return 'fld_1c3e4889b8aa4be297722d2384155cd4'; // Student Reviews
  }

  if (service === 'wishlist-service') return 'fld_1f7086bc70a94aa9a20cb74af807da5f';

  if (service === 'instructor-service') {
    const parentId = 'fld_3b6372021792421a8fd702de0e3697ef';
    if (p.includes('/dashboard')) return 'fld_7454ebf3de8943b79eed58d78e0d5f1d';
    if (p.includes('/module')) return 'fld_b88d471b43a2486291749e65cdb6b141';
    if (p.includes('/analytics')) return 'fld_7a233cfc611a44908dcc64942420cb10';
    if (p.includes('/content')) return 'fld_c3eedb371180489cb82395c7aacaee5d';
    if (p.includes('/grading')) return 'fld_f0c0a968b3a74708bd39feb51d6bbb33';
    if (p.includes('/announcements')) return 'fld_f98a67065fa849c88a958cc40f2aa7bf';
    return 'fld_7c116db1de5446f8b40c7f98fde7432d'; // Course Management
  }

  if (service === 'notification-service') {
    const parentId = 'fld_80e2e92c80824188a0bf9e24194676a2';
    if (p.includes('/device-token') || p.includes('/fcm')) return 'fld_109369b0108746fd99f1db8d4e3bbe72';
    if (p.includes('/instructor')) return 'fld_0b6c4c211ff540b8832f7ab12928da39';
    if (p.includes('/certificate')) return 'fld_c52ec79edc9245d89f300b508dd78a2f';
    if (p.includes('/announcement')) return 'fld_815592eb6d85492e8faecf3317397c1f';
    return 'fld_675638189bb84d5bb4f5ea272a02e084'; // General Notifications
  }

  // Fallback to full-course or general
  return 'fld_93dd4d4797794f9dbc0fe2d88f778dd9';
}

// 4. Add all 478 audited endpoints from api_inventory.json
let addedEndpoints = 0;
for (const ep of apiInventory) {
  const gatewayPath = ep.gatewayPath;
  const sig = `${ep.httpMethod}:{{ _.baseUrl }}${gatewayPath.replace(/\{[^}]+\}/g, '').replace(/:\w+/g, '').split('?')[0]}`;
  if (handledSignatures.has(sig)) continue;
  handledSignatures.add(sig);

  const folderId = resolveFolderForAuditedEndpoint(ep);
  const reqId = `req_aud_${crypto.createHash('md5').update(ep.service + ep.httpMethod + gatewayPath).digest('hex').substring(0, 24)}`;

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

  requestMap.set(reqId, reqDoc);
  addedEndpoints++;
}

console.log(`Added ${addedEndpoints} newly audited requests to their corresponding service subfolders.`);
console.log(`Total active requests in collection: ${requestMap.size}`);

// 5. Purge all empty folders that have 0 requests AND 0 non-empty child folders
let activeRequests = Array.from(requestMap.values());
let activeFolders = Array.from(folderMap.values());

let changed = true;
while (changed) {
  changed = false;
  const currentReqParentIds = new Set(activeRequests.map(r => r.parentId));
  const currentFolderParentIds = new Set(activeFolders.map(f => f.parentId));

  const filtered = activeFolders.filter(f => {
    // Keep root folder
    if (f._id === rootFolderId) return true;
    // Keep if it has direct requests
    if (currentReqParentIds.has(f._id)) return true;
    // Keep if it has child folders
    if (currentFolderParentIds.has(f._id)) return true;
    // Otherwise it is completely empty! Drop it!
    changed = true;
    return false;
  });
  activeFolders = filtered;
}

console.log(`Retained ${activeFolders.length} active, non-empty folders.`);

// Verify: check if any folder has 0 requests directly and 0 in children
const reqCountMap = {};
activeRequests.forEach(r => { reqCountMap[r.parentId] = (reqCountMap[r.parentId] || 0) + 1; });

let emptyFolderCount = 0;
activeFolders.forEach(f => {
  const direct = reqCountMap[f._id] || 0;
  const children = activeFolders.filter(c => c.parentId === f._id);
  const childReqs = children.reduce((sum, c) => sum + (reqCountMap[c._id] || 0), 0);
  if (direct === 0 && childReqs === 0) {
    emptyFolderCount++;
    console.warn(`WARNING: Folder still empty: ${f.name} (${f._id})`);
  }
});

console.log(`Verification: Empty folders count = ${emptyFolderCount}`);

// 6. Write back to Insomnia NeDB databases
const writeNeDb = (file, docs) => {
  const p = path.join(insomniaDir, file);
  const content = docs.map(d => JSON.stringify(d)).join('\n') + '\n';
  fs.writeFileSync(p, content, 'utf8');
};

// Workspaces
let workspaces = fs.readFileSync(path.join(insomniaDir, 'insomnia.Workspace.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
let ws = workspaces.find(w => w._id === targetWsId);
if (ws) {
  ws.name = 'lms';
  ws.parentId = 'proj_6be7f19e18fc48c4be7f5f4081211f9c';
  ws.modified = Date.now();
}
writeNeDb('insomnia.Workspace.db', workspaces);

// Projects
let projects = fs.readFileSync(path.join(insomniaDir, 'insomnia.Project.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
writeNeDb('insomnia.Project.db', projects);

// Environments
let environments = fs.readFileSync(path.join(insomniaDir, 'insomnia.Environment.db'), 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
writeNeDb('insomnia.Environment.db', environments);

// RequestGroups & Requests
writeNeDb('insomnia.RequestGroup.db', activeFolders);
writeNeDb('insomnia.Request.db', activeRequests);

console.log('Successfully written compacted, verified databases to %APPDATA%\\Insomnia');

// 7. Generate export files (lms_insomnia_export.json)
const exportDoc = {
  _type: 'export',
  __export_format: 4,
  __export_date: new Date().toISOString(),
  __export_source: 'insomnia.desktop.app:v13.4.0',
  resources: [
    ws,
    environments.find(e => e.parentId === targetWsId),
    ...activeFolders,
    ...activeRequests
  ].filter(Boolean)
};

const rootExportPath = path.join(ROOT_DIR, 'lms_insomnia_export.json');
const docsExportPath = path.join(ROOT_DIR, 'docs', 'asivo-2', 'api-contract-audit', 'lms_insomnia_export.json');
const rootLegacyExportPath = path.join(ROOT_DIR, 'lms-insomnia-collection.json');

fs.writeFileSync(rootExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(docsExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(rootLegacyExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');

console.log(`Generated export files successfully (${exportDoc.resources.length} resources).`);

