const fs = require('fs');
const path = require('path');

const UI_SRC = 'C:\\Users\\SHIVASAI\\OneDrive\\Desktop\\FD_LMS\\UI\\src';
const calls = [];

function walk(dir) {
  if (!fs.existsSync(dir)) return;
  const entries = fs.readdirSync(dir, { withFileTypes: true });
  for (const entry of entries) {
    const full = path.join(dir, entry.name);
    if (entry.isDirectory()) {
      walk(full);
    } else if (entry.name.endsWith('.js') || entry.name.endsWith('.jsx')) {
      const code = fs.readFileSync(full, 'utf8');
      // match (client|api|axios|authFetch|http)\.(get|post|put|patch|delete)('path')
      const regex = /(?:client|apiClient|api|axios|authFetch|http)\s*\.\s*(get|post|put|patch|delete)\s*\(\s*[`'"]([^`'"]+)[`'"]/gi;
      let m;
      while ((m = regex.exec(code)) !== null) {
        let p = m[2];
        if (p.startsWith('/')) {
          calls.push({
            file: path.relative(UI_SRC, full),
            method: m[1].toUpperCase(),
            endpoint: p.split('?')[0]
          });
        }
      }

      // Also match endpoints defined as constants e.g. `/api/v1/...`
      const rawApiRegex = /['"`](\/api\/v1\/[^'"`\s?#]+)['"`]/g;
      let m2;
      while ((m2 = rawApiRegex.exec(code)) !== null) {
        calls.push({
          file: path.relative(UI_SRC, full),
          method: 'GET', // default
          endpoint: m2[1]
        });
      }
    }
  }
}

walk(UI_SRC);

// Deduplicate
const uniqueMap = new Map();
for (const c of calls) {
  const norm = c.endpoint.replace(/\$\{[^}]+\}/g, '{param}').replace(/\{[^}]+\}/g, '{param}');
  const key = `${c.method} ${norm}`;
  if (!uniqueMap.has(key)) {
    uniqueMap.set(key, { ...c, normalized: norm, files: new Set([c.file]) });
  } else {
    uniqueMap.get(key).files.add(c.file);
  }
}

const uniqueList = Array.from(uniqueMap.values()).map(u => ({
  method: u.method,
  endpoint: u.endpoint,
  normalized: u.normalized,
  files: Array.from(u.files)
}));

console.log(`Found ${calls.length} raw UI invocations.`);
console.log(`Found ${uniqueList.length} unique UI endpoints.`);

const outDir = path.join(__dirname, '..', 'docs', 'asivo-2', 'api-contract-audit');
if (!fs.existsSync(outDir)) fs.mkdirSync(outDir, { recursive: true });

fs.writeFileSync(path.join(outDir, 'frontend_endpoints.json'), JSON.stringify(uniqueList, null, 2), 'utf8');
console.log(`Saved unique frontend API inventory to ${path.join(outDir, 'frontend_endpoints.json')}`);

