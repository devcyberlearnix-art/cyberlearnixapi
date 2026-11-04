const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..');
const apiInventoryPath = path.join(ROOT_DIR, 'docs', 'api-audit', 'api_inventory.json');
const endpoints = JSON.parse(fs.readFileSync(apiInventoryPath, 'utf8'));

const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const readNeDb = (file) => fs.readFileSync(path.join(insomniaDir, file), 'utf8').split('\n').filter(Boolean).map(l => {
  try { return JSON.parse(l); } catch (e) { return null; }
}).filter(Boolean);

const wsId = 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9';
const groups = readNeDb('insomnia.RequestGroup.db');
const reqs = readNeDb('insomnia.Request.db');

// All group IDs under wsId
const groupIds = new Set();
function findGroups(parentId) {
  for (const g of groups) {
    if (g.parentId === parentId) {
      groupIds.add(g._id);
      findGroups(g._id);
    }
  }
}
findGroups(wsId);

const lmsReqs = reqs.filter(r => r.parentId === wsId || groupIds.has(r.parentId));
console.log(`Insomnia has ${lmsReqs.length} requests under workspace ${wsId}.`);
console.log(`Audited backend has ${endpoints.length} endpoints.`);

// Normalize url for comparison
function cleanUrl(url) {
  if (!url) return '';
  return url.replace(/^https?:\/\/[^\/]+/, '')
            .replace(/^\{\{\s*_\.baseUrl\s*\}\}/, '')
            .replace(/^\{\{\s*base_url\s*\}\}/, '')
            .replace(/\/+/g, '/')
            .split('?')[0]
            .replace(/\/+$/, '');
}

// Compare
let matched = 0;
const unmatchedEndpoints = [];
for (const ep of endpoints) {
  const normEpPath = ep.gatewayPath.replace(/\{[^}]+\}/g, '').replace(/\/+/g, '/').replace(/\/+$/, '');
  const found = lmsReqs.find(r => {
    if (r.method !== ep.httpMethod) return false;
    const normReqPath = cleanUrl(r.url).replace(/\{[^}]+\}/g, '').replace(/\/+/g, '/').replace(/\/+$/, '');
    return normReqPath === normEpPath || (normReqPath.includes(normEpPath) && normEpPath.length > 5);
  });
  if (found) {
    matched++;
  } else {
    unmatchedEndpoints.push(ep);
  }
}

console.log(`Matched ${matched} / ${endpoints.length} endpoints directly to existing Insomnia requests.`);
console.log(`Unmatched / Missing in Insomnia: ${unmatchedEndpoints.length}`);

// Group missing by service
const missingByService = {};
unmatchedEndpoints.forEach(e => {
  missingByService[e.service] = (missingByService[e.service] || 0) + 1;
});
console.log('\nMissing endpoints by service:');
console.table(missingByService);

