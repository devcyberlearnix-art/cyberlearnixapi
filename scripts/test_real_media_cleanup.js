const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

async function testRealMediaCleanup() {
  console.log('================================================================');
  console.log('CONTROLLED REAL MEDIA DELETION & RETENTION INTEGRITY TEST');
  console.log('================================================================\n');

  // 1. Login Admin
  const adminLogin = await (await fetch('http://localhost:8079/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email: 'dev.cyberlearnix@gmail.com', password: 'MainAdmin@123' })
  })).json();
  const token = adminLogin.authentication?.accessToken;
  if (!token) {
    throw new Error('Admin login failed');
  }

  const cmsDir = path.resolve('uploads/cms');
  const uploadsDir = path.resolve('uploads');

  const fileA_oldOrphan = path.join(cmsDir, '11111111-2222-3333-4444-555555555551_orphan_old.png');
  const fileB_newOrphan = path.join(cmsDir, '11111111-2222-3333-4444-555555555552_orphan_new.png');
  const fileC_referenced = path.join(cmsDir, '11111111-2222-3333-4444-555555555553_referenced_old.png');
  const fileD_outside = path.join(uploadsDir, 'outside_protected_test.txt');

  const dummyContent = Buffer.from('TEST_IMAGE_CONTENT_' + Date.now());

  fs.writeFileSync(fileA_oldOrphan, dummyContent);
  fs.writeFileSync(fileB_newOrphan, dummyContent);
  fs.writeFileSync(fileC_referenced, dummyContent);
  fs.writeFileSync(fileD_outside, dummyContent);

  // Set fileA and fileC mtime to 48 hours ago
  const oldTime = (Date.now() - 48 * 3600 * 1000) / 1000;
  fs.utimesSync(fileA_oldOrphan, oldTime, oldTime);
  fs.utimesSync(fileC_referenced, oldTime, oldTime);

  // Insert reference for fileC into cms_site_settings table
  execSync(
    'docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_admin_db -c "INSERT INTO cms_site_settings (id, setting_group, setting_key, setting_value, updated_at) VALUES (\'99999999-2222-3333-4444-555555555553\', \'GENERAL\', \'test_safe_ref\', \'/api/v1/public/media/11111111-2222-3333-4444-555555555553_referenced_old.png\', NOW()) ON CONFLICT (setting_key) DO UPDATE SET setting_value = EXCLUDED.setting_value;"',
    { stdio: 'ignore' }
  );

  console.log('1. Test Files Initialized on Disk:');
  console.log('   File A (Old Unreferenced, 48h):', fs.existsSync(fileA_oldOrphan));
  console.log('   File B (New Unreferenced, <24h):', fs.existsSync(fileB_newOrphan));
  console.log('   File C (Old Referenced in DB, 48h):', fs.existsSync(fileC_referenced));
  console.log('   File D (Outside upload root):', fs.existsSync(fileD_outside));

  // 2. Execute REAL media cleanup with dryRun=false
  console.log('\n2. Executing Real Cleanup (dryRun=false, retentionHours=24)...');
  const cleanupRes = await fetch('http://localhost:8079/api/v1/admin/media/cleanup?dryRun=false&retentionHours=24', {
    method: 'POST',
    headers: { 'Authorization': 'Bearer ' + token }
  });
  console.log('   Cleanup HTTP Status:', cleanupRes.status);
  const data = await cleanupRes.json();
  console.log('   Cleanup Output:', JSON.stringify(data.data, null, 2));

  // 3. Check file existence after real deletion
  const aExists = fs.existsSync(fileA_oldOrphan);
  const bExists = fs.existsSync(fileB_newOrphan);
  const cExists = fs.existsSync(fileC_referenced);
  const dExists = fs.existsSync(fileD_outside);

  console.log('\n3. Real Deletion & Protection Assertions:');
  const test1 = !aExists;
  const test2 = bExists;
  const test3 = cExists;
  const test4 = dExists;

  console.log('   [Assertion 1] File A (Old unreferenced) was ACTUALLY DELETED:', test1 ? 'PASS' : 'FAIL');
  console.log('   [Assertion 2] File B (New unreferenced) was PROTECTED (retention):', test2 ? 'PASS' : 'FAIL');
  console.log('   [Assertion 3] File C (Active DB reference) was PROTECTED (whitelist):', test3 ? 'PASS' : 'FAIL');
  console.log('   [Assertion 4] File D (Outside uploads/cms) was NEVER TOUCHED:', test4 ? 'PASS' : 'FAIL');

  // 4. Clean up remaining test files and DB setting
  if (fs.existsSync(fileB_newOrphan)) fs.unlinkSync(fileB_newOrphan);
  if (fs.existsSync(fileC_referenced)) fs.unlinkSync(fileC_referenced);
  if (fs.existsSync(fileD_outside)) fs.unlinkSync(fileD_outside);
  execSync('docker exec cyberlearnix-postgres psql -U cyberlearnix -d lms_admin_db -c "DELETE FROM cms_site_settings WHERE setting_key = \'test_safe_ref\';"', { stdio: 'ignore' });

  console.log('\n4. Test cleanup complete.');

  const allPassed = test1 && test2 && test3 && test4;
  console.log(`\nOverall Real Deletion Test Result: ${allPassed ? 'ALL PASSED (SAFE DELETION VERIFIED)' : 'FAILED'}`);
  return allPassed;
}

testRealMediaCleanup().catch(console.error);
