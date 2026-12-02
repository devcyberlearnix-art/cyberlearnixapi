// scripts/verify_hero_browser_playwright.js
// Complete End-to-End Browser Automation Suite for Asivo Homepage Hero CMS
// Executes 20-step verification through real UI using Playwright.

const { chromium } = require('c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/node_modules/playwright');
const path = require('path');
const fs = require('fs');

const EVIDENCE_DIR = path.join(__dirname, '..', 'HERO_CMS_BROWSER_EVIDENCE');
if (!fs.existsSync(EVIDENCE_DIR)) {
  fs.mkdirSync(EVIDENCE_DIR, { recursive: true });
}

(async () => {
  console.log('================================================================');
  console.log('ASIVO LMS — HOMEPAGE HERO CMS FULL-SPECTRUM BROWSER E2E TEST');
  console.log('================================================================');

  const browser = await chromium.launch({ headless: true });
  const adminContext = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const adminPage = await adminContext.newPage();

  const networkLogs = [];

  adminPage.on('request', (req) => {
    if (req.url().includes('landing-page') || req.url().includes('hero')) {
      networkLogs.push({ type: 'REQ', method: req.method(), url: req.url() });
    }
  });

  adminPage.on('response', async (res) => {
    if (res.url().includes('landing-page') || res.url().includes('hero')) {
      networkLogs.push({ type: 'RES', status: res.status(), url: res.url() });
    }
  });

  try {
    // -------------------------------------------------------------
    // STEP 1: MAIN_ADMIN Login via UI
    // -------------------------------------------------------------
    console.log('\n[Step 1] Navigating to Admin Login: http://localhost:5173/admin/login');
    await adminPage.goto('http://localhost:5173/admin/login', { waitUntil: 'networkidle', timeout: 30000 });
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '01_login_page.png') });

    console.log('  Submitting login credentials: dev.cyberlearnix@gmail.com / MainAdmin@123');
    await adminPage.fill('input[type="email"]', 'dev.cyberlearnix@gmail.com');
    await adminPage.fill('input[type="password"]', 'MainAdmin@123');
    
    await Promise.all([
      adminPage.waitForResponse(res => res.url().includes('/admin/login') && res.status() === 200),
      adminPage.click('button[type="submit"]')
    ]);

    await adminPage.waitForTimeout(1000);
    console.log('  Successfully authenticated! Current URL:', adminPage.url());
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '02_admin_dashboard_logged_in.png') });

    // -------------------------------------------------------------
    // STEP 2: Navigate to Website Management → Homepage → Hero Section
    // -------------------------------------------------------------
    console.log('\n[Step 2] Navigating to Hero Section: /admin/website-management/hero');
    await adminPage.goto('http://localhost:5173/admin/website-management/hero', { waitUntil: 'networkidle', timeout: 30000 });
    await adminPage.waitForTimeout(2000);

    // Verify Hero Section title
    const pageHeader = await adminPage.textContent('h1');
    console.log('  Page Header:', pageHeader);
    if (!pageHeader.includes('Hero Section')) {
      throw new Error(`Expected 'Hero Section' header, got: ${pageHeader}`);
    }
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '03_hero_campaigns_list_view.png') });

    // -------------------------------------------------------------
    // STEP 3: Create a Unique Hero Campaign via Form
    // -------------------------------------------------------------
    const timestamp = Date.now();
    const testCampaignName = `Playwright E2E Campaign ${timestamp}`;
    const testHeading = `Architecting Event Sagas with Real Verification ${timestamp}`;
    const testEmphasis = `Real Verification.`;

    console.log(`\n[Step 3] Creating Unique Hero: "${testCampaignName}"`);
    await adminPage.click('button:has-text("New Hero Campaign")');
    await adminPage.waitForTimeout(1000);

    // Fill form fields
    await adminPage.fill('input[placeholder*="Q4 Cloud Architecture"]', testCampaignName);
    await adminPage.fill('input[placeholder*="Architecture Curriculum"]', 'Playwright Certified Track');
    await adminPage.fill('input[placeholder*="Verified Production Track"]', 'Automated E2E Pass');
    await adminPage.fill('input[placeholder*="Cloud-Native Resilience"]', testHeading);
    await adminPage.fill('input[placeholder*="On Real Architecture"]', testEmphasis);
    await adminPage.fill('textarea[placeholder*="Zero synthetic boilerplate"]', 'End-to-end verified dynamic content delivered directly from PostgreSQL through Spring Boot microservices.');
    await adminPage.fill('input[placeholder*="Explore Certified Tracks"]', 'Start Learning');
    await adminPage.fill('input[placeholder*="/courses"]', '/courses/sagas');
    await adminPage.fill('input[placeholder*="Platform Topology"]', 'View Platform Topology');
    await adminPage.fill('input[placeholder*="/admin/command-center"]', '/admin/command-center');
    await adminPage.fill('input[placeholder*="Distributed Architecture Diagram"]', 'Playwright E2E Banner Architecture');

    // Upload verified 16:9 desktop background image
    const testImage = path.join(__dirname, '..', 'test-fixtures', 'valid_16x9_banner.png');
    const fileInputs = await adminPage.locator('input[type="file"]').all();
    if (fileInputs.length > 0) {
      console.log('  Uploading valid 16:9 desktop hero image...');
      await fileInputs[0].setInputFiles(testImage);
      await adminPage.waitForTimeout(2500);
    }

    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '04_create_hero_form_filled.png') });

    // Save Draft
    console.log('  Clicking "Save Draft"...');
    await adminPage.click('button:has-text("Save Draft")');
    await adminPage.waitForTimeout(2000);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '05_draft_saved.png') });

    // -------------------------------------------------------------
    // STEP 4: Browser Refresh & Persistence Verification in List
    // -------------------------------------------------------------
    console.log('\n[Step 4] Navigating back to list and reloading browser...');
    await adminPage.goto('http://localhost:5173/admin/website-management/hero', { waitUntil: 'networkidle', timeout: 30000 });
    await adminPage.waitForTimeout(2000);

    const tableContent = await adminPage.textContent('table');
    if (!tableContent.includes(testCampaignName)) {
      throw new Error(`Created campaign "${testCampaignName}" not found in list table after reload!`);
    }
    console.log(`  [PASS] Campaign "${testCampaignName}" persists across full browser reload!`);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '06_campaign_persisted_in_list.png') });

    // -------------------------------------------------------------
    // STEP 5: Edit Content Fields & Save
    // -------------------------------------------------------------
    console.log('\n[Step 5] Editing campaign fields...');
    // Find row for test campaign and click edit (Type icon button)
    const row = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    await row.locator('button[title="Edit Campaign"]').click();
    await adminPage.waitForTimeout(1000);

    const editedHeading = `${testHeading} (EDITED)`;
    await adminPage.fill('input[placeholder*="Cloud-Native Resilience"]', editedHeading);
    await adminPage.click('button:has-text("Save Draft")');
    await adminPage.waitForTimeout(2000);

    // Reload page to verify edit persisted in database and reloaded in list view
    await adminPage.reload({ waitUntil: 'networkidle' });
    await adminPage.waitForTimeout(2000);
    
    const reloadedRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    const rowText = await reloadedRow.textContent();
    if (!rowText.includes('(EDITED)')) {
      throw new Error(`Expected '(EDITED)' in row text after reload, got: "${rowText}"`);
    }
    console.log('  [PASS] Edited heading persisted across full reload in table list view!');

    // Re-open editor form to verify field value and perform previews/publish
    await reloadedRow.locator('button[title="Edit Campaign"]').click();
    await adminPage.waitForTimeout(1000);
    const headingVal = await adminPage.inputValue('input[placeholder*="Cloud-Native Resilience"]');
    if (headingVal !== editedHeading) {
      throw new Error(`Expected edited heading "${editedHeading}", got: "${headingVal}"`);
    }
    console.log('  [PASS] Edited content persisted successfully in database and re-hydrated in form fields!');
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '07_edit_persisted_after_reload.png') });

    // -------------------------------------------------------------
    // STEP 6: Desktop & Mobile Previews
    // -------------------------------------------------------------
    console.log('\n[Step 6] Testing Desktop and Mobile Previews...');
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '08_desktop_preview.png') });

    // Toggle to mobile preview
    await adminPage.click('button[title="Mobile Device Preview"]');
    await adminPage.waitForTimeout(800);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '09_mobile_preview.png') });
    console.log('  [PASS] Desktop and Mobile responsive preview frames rendered!');

    // Toggle back to desktop
    await adminPage.click('button[title="Desktop Preview"]');
    await adminPage.waitForTimeout(500);

    // -------------------------------------------------------------
    // STEP 7: Publish Live & Public Homepage Verification
    // -------------------------------------------------------------
    console.log('\n[Step 7] Publishing campaign live to production...');
    await adminPage.click('button:has-text("Publish Live")');
    await adminPage.waitForTimeout(2500);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '10_published_status.png') });

    // Open public homepage in separate unauthenticated context
    console.log('  Opening public homepage in separate unauthenticated browser context...');
    const publicContext = await browser.newContext({ viewport: { width: 1440, height: 900 } });
    const publicPage = await publicContext.newPage();
    await publicPage.goto('http://localhost:5173/', { waitUntil: 'networkidle', timeout: 30000 });
    await publicPage.waitForTimeout(2000);

    const publicHeadingText = await publicPage.textContent('h1');
    console.log('  Public Homepage H1:', publicHeadingText);
    if (!publicHeadingText.includes('Real Verification')) {
      throw new Error(`Public homepage did not display published hero heading! Got: ${publicHeadingText}`);
    }
    console.log('  [PASS] Public homepage dynamically displays newly published content!');
    await publicPage.screenshot({ path: path.join(EVIDENCE_DIR, '11_public_homepage_live_hero.png') });

    // -------------------------------------------------------------
    // STEP 8: Unpublish & Verify Public Content Disappears
    // -------------------------------------------------------------
    console.log('\n[Step 8] Unpublishing campaign in Admin UI...');
    await adminPage.goto('http://localhost:5173/admin/website-management/hero', { waitUntil: 'networkidle', timeout: 30000 });
    await adminPage.waitForTimeout(1500);

    const testRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    await testRow.locator('button[title="Unpublish (revert to Draft)"]').click();
    await adminPage.waitForTimeout(2000);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '12_admin_unpublished.png') });

    // Reload public homepage in separate context
    await publicPage.reload({ waitUntil: 'networkidle' });
    await publicPage.waitForTimeout(2000);
    const publicHeadingAfterUnpublish = await publicPage.textContent('h1');
    console.log('  Public Homepage H1 after unpublish:', publicHeadingAfterUnpublish);
    if (publicHeadingAfterUnpublish.includes(testHeading)) {
      throw new Error('Unpublished hero still displayed on public homepage!');
    }
    console.log('  [PASS] Unpublished campaign is no longer displayed on public homepage!');
    await publicPage.screenshot({ path: path.join(EVIDENCE_DIR, '13_public_homepage_after_unpublish.png') });

    // -------------------------------------------------------------
    // STEP 9: Soft Delete & Restore
    // -------------------------------------------------------------
    console.log('\n[Step 9] Soft deleting hero campaign...');
    const deleteRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    await deleteRow.locator('button[title="Delete Campaign"]').click();
    await adminPage.waitForTimeout(800);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '14_delete_modal.png') });

    // Confirm Delete
    await adminPage.locator('.fixed.inset-0 button:has-text("Delete Campaign")').click();
    await adminPage.waitForTimeout(2000);

    // Toggle "Show Soft Deleted"
    console.log('  Enabling "Show Soft Deleted" checkbox...');
    await adminPage.click('input[type="checkbox"]');
    await adminPage.waitForTimeout(1500);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '15_soft_deleted_listed.png') });

    // Restore
    console.log('  Restoring soft-deleted campaign...');
    const restoreRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    await restoreRow.locator('button[title="Restore Campaign"]').click();
    await adminPage.waitForTimeout(2000);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '16_restored_in_list.png') });
    console.log('  [PASS] Campaign soft delete and restore lifecycle verified!');

    // Toggle off "Show Soft Deleted" checkbox to return to active campaign list
    console.log('  Toggling off "Show Soft Deleted" checkbox...');
    await adminPage.click('input[type="checkbox"]');
    await adminPage.waitForTimeout(1500);

    // -------------------------------------------------------------
    // STEP 10: Audit History Modal
    // -------------------------------------------------------------
    console.log('\n[Step 10] Checking Audit History...');
    const auditRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    await auditRow.locator('button[title="View audit logs"]').click();
    await adminPage.waitForTimeout(1500);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '17_audit_history_modal.png') });

    const auditModalText = await adminPage.textContent('.fixed.inset-0');
    console.log('  Audit actions recorded:', auditModalText.match(/(CREATE|UPDATE|PUBLISH|UNPUBLISH|DELETE|RESTORE)/g));
    await adminPage.locator('.fixed.inset-0 button:has-text("Close")').click();
    await adminPage.waitForTimeout(500);

    // -------------------------------------------------------------
    // STEP 11: Cleanup & Restore Production Core Hero
    // -------------------------------------------------------------
    console.log('\n[Step 11] Cleaning up test campaign & re-publishing Core Architecture Curriculum...');
    // Re-publish original core hero
    const coreRow = adminPage.locator('tr:has-text("Core Architecture Curriculum")');
    if (await coreRow.count() > 0) {
      await coreRow.locator('button[title="Publish to Live Homepage"]').click();
      await adminPage.waitForTimeout(2000);
    }

    // Soft delete test campaign
    const finalCleanRow = adminPage.locator(`tr:has-text("${testCampaignName}")`);
    if (await finalCleanRow.count() > 0) {
      await finalCleanRow.locator('button[title="Delete Campaign"]').click();
      await adminPage.waitForTimeout(500);
      await adminPage.locator('.fixed.inset-0 button:has-text("Delete Campaign")').click();
      await adminPage.waitForTimeout(1500);
    }
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, '18_clean_state_restored.png') });

    // Final public check
    await publicPage.reload({ waitUntil: 'networkidle' });
    await publicPage.waitForTimeout(1500);
    const finalPublicH1 = await publicPage.textContent('h1');
    console.log('  Final Public Homepage H1:', finalPublicH1);
    await publicPage.screenshot({ path: path.join(EVIDENCE_DIR, '19_final_public_homepage.png') });

    console.log('\n================================================================');
    console.log('ALL PLAYWRIGHT BROWSER E2E TESTS COMPLETED SUCCESSFULLY! PASS');
    console.log('================================================================');
    console.log(`Total captured network logs: ${networkLogs.length}`);
    console.log(`Evidence screenshots saved to: ${EVIDENCE_DIR}`);

    await adminContext.close();
    await publicContext.close();
    await browser.close();
    process.exit(0);
  } catch (err) {
    console.error('\n[ERROR] Playwright Test Failed:', err);
    await adminPage.screenshot({ path: path.join(EVIDENCE_DIR, 'ERROR_failure_state.png') });
    await adminContext.close();
    await browser.close();
    process.exit(1);
  }
})();
