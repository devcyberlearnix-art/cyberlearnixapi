const fs = require('fs');
const path = require('path');

const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const readNeDb = (file) => {
  const p = path.join(insomniaDir, file);
  if (!fs.existsSync(p)) return [];
  return fs.readFileSync(p, 'utf8').split('\n').filter(Boolean).map(l => {
    try { return JSON.parse(l); } catch (e) { return null; }
  }).filter(Boolean);
};

const workspaces = readNeDb('insomnia.Workspace.db');
const environments = readNeDb('insomnia.Environment.db');
const requestGroups = readNeDb('insomnia.RequestGroup.db');
const requests = readNeDb('insomnia.Request.db');

console.log('Workspaces found:', workspaces.map(w => ({ id: w._id, name: w.name, scope: w.scope })));

for (const ws of workspaces) {
  const envs = environments.filter(e => e.parentId === ws._id);
  const groups = requestGroups.filter(g => g.parentId === ws._id);
  const directReqs = requests.filter(r => r.parentId === ws._id);
  
  // count total requests recursively under this workspace
  const groupIds = new Set(groups.map(g => g._id));
  let added = true;
  while (added) {
    added = false;
    for (const g of requestGroups) {
      if (groupIds.has(g.parentId) && !groupIds.has(g._id)) {
        groupIds.add(g._id);
        added = true;
      }
    }
  }
  const allReqs = requests.filter(r => r.parentId === ws._id || groupIds.has(r.parentId));
  
  console.log(`\nWorkspace: "${ws.name}" (_id: ${ws._id})`);
  console.log(`  Total requests under workspace: ${allReqs.length}`);
  console.log(`  Root folders: ${groups.map(g => g.name).join(', ')}`);
  console.log(`  Environments:`, envs.map(e => ({ id: e._id, name: e.name, data: e.data })));
}

