const fs = require('fs');
const path = require('path');

const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');
const exportPath = path.join(__dirname, '..', 'lms_insomnia_export.json');
const exportDoc = JSON.parse(fs.readFileSync(exportPath, 'utf8'));

console.log(`Loaded export document with ${exportDoc.resources.length} resources.`);

// Separate resources by type
const wsResources = exportDoc.resources.filter(r => r.type === 'Workspace');
const envResources = exportDoc.resources.filter(r => r.type === 'Environment');
const groupResources = exportDoc.resources.filter(r => r.type === 'RequestGroup');
const reqResources = exportDoc.resources.filter(r => r.type === 'Request');

function deduplicateAndSave(filename, resourcesToMerge, idKey = '_id') {
  const filePath = path.join(insomniaDir, filename);
  let existingDocs = [];
  if (fs.existsSync(filePath)) {
    existingDocs = fs.readFileSync(filePath, 'utf8')
      .split('\n')
      .filter(Boolean)
      .map(l => {
        try { return JSON.parse(l); } catch (e) { return null; }
      })
      .filter(Boolean);
  }

  // Create map of existing documents
  const docMap = new Map();
  existingDocs.forEach(d => {
    if (d[idKey]) docMap.set(d[idKey], d);
  });

  // Merge / overwrite with our audited resources
  resourcesToMerge.forEach(r => {
    docMap.set(r[idKey], r);
  });

  // Write compacted file (one line per unique _id)
  const compacted = Array.from(docMap.values()).map(d => JSON.stringify(d)).join('\n') + '\n';
  fs.writeFileSync(filePath, compacted, 'utf8');
  console.log(`Compacted ${filename}: ${docMap.size} unique records written.`);
}

// 1. Workspaces
deduplicateAndSave('insomnia.Workspace.db', wsResources);

// 2. Projects (ensure parent project is named 'lms')
const projPath = path.join(insomniaDir, 'insomnia.Project.db');
if (fs.existsSync(projPath)) {
  const projs = fs.readFileSync(projPath, 'utf8').split('\n').filter(Boolean).map(l => JSON.parse(l));
  const pMap = new Map();
  projs.forEach(p => pMap.set(p._id, p));
  for (const [id, p] of pMap.entries()) {
    if (p.name === 'CyberLearnix LMS - Complete API Collection' || p.name === 'lms') {
      p.name = 'lms';
      pMap.set(id, p);
    }
  }
  fs.writeFileSync(projPath, Array.from(pMap.values()).map(d => JSON.stringify(d)).join('\n') + '\n', 'utf8');
  console.log('Compacted insomnia.Project.db');
}

// 3. Environments
deduplicateAndSave('insomnia.Environment.db', envResources);

// 4. RequestGroups (Folders)
deduplicateAndSave('insomnia.RequestGroup.db', groupResources);

// 5. Requests
deduplicateAndSave('insomnia.Request.db', reqResources);

console.log('\nInsomnia NeDB databases successfully compacted and synchronized while process is stopped!');

