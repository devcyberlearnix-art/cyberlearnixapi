const fs = require('fs');
const path = require('path');

const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');

// 1. Update insomnia.Workspace.db: set LMS workspace parentId to proj_6be7f19e18fc48c4be7f5f4081211f9c (My first project)
const wsPath = path.join(insomniaDir, 'insomnia.Workspace.db');
if (fs.existsSync(wsPath)) {
  const workspaces = fs.readFileSync(wsPath, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
  const wsMap = new Map();
  workspaces.forEach(w => wsMap.set(w._id, w));
  if (wsMap.has('wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9')) {
    const lmsWs = wsMap.get('wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9');
    lmsWs.parentId = 'proj_6be7f19e18fc48c4be7f5f4081211f9c'; // attach to default active project
    lmsWs.name = 'lms';
    wsMap.set('wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9', lmsWs);
  }
  fs.writeFileSync(wsPath, Array.from(wsMap.values()).map(w => JSON.stringify(w)).join('\n') + '\n', 'utf8');
  console.log('Updated insomnia.Workspace.db');
}

// 2. Update insomnia.Project.db: ensure proj_cc72f7ebff3847a8baf96a91a8ec12e2 exists
const projPath = path.join(insomniaDir, 'insomnia.Project.db');
if (fs.existsSync(projPath)) {
  const projects = fs.readFileSync(projPath, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
  const pMap = new Map();
  projects.forEach(p => pMap.set(p._id, p));
  if (!pMap.has('proj_cc72f7ebff3847a8baf96a91a8ec12e2')) {
    pMap.set('proj_cc72f7ebff3847a8baf96a91a8ec12e2', {
      _id: 'proj_cc72f7ebff3847a8baf96a91a8ec12e2',
      type: 'Project',
      parentId: 'org_de41df73-6b37-459e-a03d-49e6b30445ce',
      modified: Date.now(),
      created: 1786021297891,
      name: 'lms',
      remoteId: null,
      gitRepositoryId: null,
      mcpStdioAccess: false
    });
  }
  fs.writeFileSync(projPath, Array.from(pMap.values()).map(p => JSON.stringify(p)).join('\n') + '\n', 'utf8');
  console.log('Updated insomnia.Project.db');
}

// 3. Update insomnia.WorkspaceMeta.db: add workspace meta for LMS
const metaPath = path.join(insomniaDir, 'insomnia.WorkspaceMeta.db');
if (fs.existsSync(metaPath)) {
  const metas = fs.readFileSync(metaPath, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
  const mMap = new Map();
  metas.forEach(m => mMap.set(m.parentId, m));
  
  const lmsMeta = {
    _id: 'wrkm_59aaee3ddf8a4f6f9ef8aafe34be1ff9',
    type: 'WorkspaceMeta',
    parentId: 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9',
    modified: Date.now(),
    created: Date.now(),
    activeActivity: 'spec',
    activeEnvironmentId: 'env_60a5d1b916ae4faea758a1c5cc09bd36',
    activeGlobalEnvironmentId: null,
    activeRequestId: 'req_841454ecad1e4f3a970e28f32aa78553',
    activeUnitTestSuiteId: null,
    gitRepositoryId: null,
    gitFilePath: null,
    gitFileLastSyncTime: null,
    pushSnapshotOnInitialize: false,
    hasUncommittedChanges: false,
    hasUnpushedChanges: false
  };
  mMap.set('wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9', lmsMeta);
  fs.writeFileSync(metaPath, Array.from(mMap.values()).map(m => JSON.stringify(m)).join('\n') + '\n', 'utf8');
  console.log('Updated insomnia.WorkspaceMeta.db');
}

console.log('Database synchronization completed successfully!');

