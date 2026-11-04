const fs = require('fs');
const path = require('path');

const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const readNeDb = (file) => fs.readFileSync(path.join(insomniaDir, file), 'utf8').split('\n').filter(Boolean).map(l => {
  try { return JSON.parse(l); } catch (e) { return null; }
}).filter(Boolean);

const ws = readNeDb('insomnia.Workspace.db').find(w => w._id === 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9');
console.log('Target Workspace:', JSON.stringify(ws, null, 2));

const envs = readNeDb('insomnia.Environment.db').filter(e => e.parentId === 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9');
console.log('\nWorkspace Environments:', JSON.stringify(envs, null, 2));

const sampleReq = readNeDb('insomnia.Request.db').find(r => r.url && r.url.includes('banners'));
console.log('\nSample Request:', JSON.stringify(sampleReq, null, 2));

const sampleGroup = readNeDb('insomnia.RequestGroup.db').find(g => g.parentId === 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9' || g.parentId.startsWith('fld_'));
console.log('\nSample Folder:', JSON.stringify(sampleGroup, null, 2));

