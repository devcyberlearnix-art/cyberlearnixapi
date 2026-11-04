const fs = require('fs');
const path = require('path');

// 1. Inspect Insomnia DBs
const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
console.log('Insomnia dir:', insomniaDir);

function readNeDb(filename) {
  const filePath = path.join(insomniaDir, filename);
  if (!fs.existsSync(filePath)) return [];
  const lines = fs.readFileSync(filePath, 'utf8').split('\n').filter(Boolean);
  return lines.map(line => {
    try {
      return JSON.parse(line);
    } catch (e) {
      return null;
    }
  }).filter(Boolean);
}

const workspaces = readNeDb('insomnia.Workspace.db');
console.log('\n--- WORKSPACES ---');
workspaces.forEach(w => console.log(`ID: ${w._id}, Name: "${w.name}", Scope: ${w.scope}`));

const environments = readNeDb('insomnia.Environment.db');
console.log('\n--- ENVIRONMENTS ---');
environments.forEach(e => {
  console.log(`ID: ${e._id}, Name: "${e.name}", ParentId: ${e.parentId}, Variables:`, Object.keys(e.data || {}));
  if (e.data && (e.data.baseUrl || e.data.base_url)) {
    console.log(`  Values: baseUrl=${e.data.baseUrl || e.data.base_url}, environment=${e.data.environment}`);
  }
});

const requestGroups = readNeDb('insomnia.RequestGroup.db');
console.log(`\nFound ${requestGroups.length} request folders in Insomnia.`);

const requests = readNeDb('insomnia.Request.db');
console.log(`Found ${requests.length} requests in Insomnia.`);

// Group requests by parentId
const reqsByParent = {};
requests.forEach(r => {
  reqsByParent[r.parentId] = reqsByParent[r.parentId] || [];
  reqsByParent[r.parentId].push(r);
});

// Group folders by parentId
const groupsByParent = {};
requestGroups.forEach(g => {
  groupsByParent[g.parentId] = groupsByParent[g.parentId] || [];
  groupsByParent[g.parentId].push(g);
});

workspaces.forEach(w => {
  const rootGroups = groupsByParent[w._id] || [];
  const rootReqs = reqsByParent[w._id] || [];
  console.log(`Workspace "${w.name}" (${w._id}) has ${rootGroups.length} root folders and ${rootReqs.length} direct requests.`);
  rootGroups.forEach(g => {
    const subGroups = groupsByParent[g._id] || [];
    const subReqs = reqsByParent[g._id] || [];
    console.log(`  Folder: "${g.name}" (${subReqs.length} reqs, ${subGroups.length} subfolders)`);
  });
});

