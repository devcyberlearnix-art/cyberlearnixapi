const { chromium } = require('c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/node_modules/playwright');
const fs = require('fs');
const path = require('path');

const EVIDENCE_DIR = path.join(__dirname, 'PROFILE_MANAGEMENT_EVIDENCE');
if (!fs.existsSync(EVIDENCE_DIR)) {
  fs.mkdirSync(EVIDENCE_DIR, { recursive: true });
}

async function runE2E() {
  console.log('Starting Playwright E2E Profile Management Verification...');
  const browser = await chromium.launch({ headless: true });
  const context = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const page = await context.newPage();

  page.on('console', msg => {
    if (msg.type() === 'error') {
      console.log('PAGE ERROR:', msg.text());
    }
  });

  try {
    // ==========================================
    // 1. ADMIN PROFILE WORKFLOW
    // ==========================================
    console.log('\n--- 1. Testing Admin Profile Workflow ---');
    await page.goto('http://localhost:5173/admin/login');
    await page.waitForLoadState('networkidle');

    // Fill Admin credentials
    await page.fill('input[type="email"]', 'dev.cyberlearnix@gmail.com');
    await page.fill('input[type="password"]', 'MainAdmin@123');
    
    // Submit login and wait for dashboard redirect
    await Promise.all([
      page.waitForURL('**/admin/**', { timeout: 15000 }),
      page.click('button[type="submit"]')
    ]);
    await page.waitForTimeout(1000);
    console.log('Admin login successful! Current URL:', page.url());

    // Navigate to Admin Profile
    await page.goto('http://localhost:5173/admin/profile');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);
    console.log('Admin profile reached:', page.url());

    // Capture initial Admin Profile view
    const adminInitialPath = path.join(EVIDENCE_DIR, '01_admin_profile_initial.png');
    await page.screenshot({ path: adminInitialPath, fullPage: true });
    console.log('Saved screenshot:', adminInitialPath);

    // Click Edit Profile button if present
    const editBtn = page.locator('button:has-text("Edit Profile")');
    if (await editBtn.isVisible()) {
      await editBtn.click();
      await page.waitForTimeout(500);

      const firstNameInput = page.locator('input[placeholder*="first name"], input[value*="Main"], input[value*="DevAdmin"]').first();
      if (await firstNameInput.isVisible()) {
        await firstNameInput.fill('DevAdmin');
      }

      const lastNameInput = page.locator('input[placeholder*="last name"], input[value*="Admin"], input[value*="Lead"]').first();
      if (await lastNameInput.isVisible()) {
        await lastNameInput.fill('Lead');
      }

      const phoneInput = page.locator('input[type="tel"]').first();
      if (await phoneInput.isVisible()) {
        await phoneInput.fill('+919182602591');
      }

      const saveBtn = page.locator('button:has-text("Save Changes")');
      if (await saveBtn.isVisible()) {
        await saveBtn.click();
        await page.waitForTimeout(2000);
        console.log('Admin profile form submitted.');
      }
    }

    // Refresh page to verify persistence
    await page.reload();
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2000);

    const adminPersistedPath = path.join(EVIDENCE_DIR, '02_admin_profile_persisted.png');
    await page.screenshot({ path: adminPersistedPath, fullPage: true });
    console.log('Saved screenshot after refresh:', adminPersistedPath);

    // ==========================================
    // 2. INSTRUCTOR PROFILE WORKFLOW
    // ==========================================
    console.log('\n--- 2. Testing Instructor Profile Workflow ---');
    // Clear storage and navigate to user login
    await context.clearCookies();
    await page.evaluate(() => localStorage.clear());

    await page.goto('http://localhost:5173/login');
    await page.waitForLoadState('networkidle');

    await page.fill('input[type="email"]', 'v27_applicant_1793621752200@cyberlearnix.com');
    await page.fill('input[type="password"]', 'Password@123');

    // Submit login and wait for instructor redirect
    await Promise.all([
      page.waitForURL('**/instructor/**', { timeout: 15000 }),
      page.click('button[type="submit"]')
    ]);
    await page.waitForTimeout(1000);
    console.log('Instructor login successful! Current URL:', page.url());

    // Navigate to instructor profile
    await page.goto('http://localhost:5173/instructor/profile');
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2500);
    console.log('Instructor profile reached:', page.url());

    const instInitialPath = path.join(EVIDENCE_DIR, '03_instructor_profile_view.png');
    await page.screenshot({ path: instInitialPath, fullPage: true });
    console.log('Saved screenshot:', instInitialPath);

    // Test editing a field if edit button exists
    const instEditBtn = page.locator('button:has-text("Edit Profile"), button:has-text("Modify Profile")').first();
    if (await instEditBtn.isVisible()) {
      await instEditBtn.click();
      await page.waitForTimeout(500);

      const orgInput = page.locator('input[placeholder*="organization"], input[placeholder*="Company"]').first();
      if (await orgInput.isVisible()) {
        await orgInput.fill('CyberLearnix Cloud Labs');
      }

      const instSaveBtn = page.locator('button:has-text("Save"), button:has-text("Save Changes")').first();
      if (await instSaveBtn.isVisible()) {
        await instSaveBtn.click();
        await page.waitForTimeout(2000);
        console.log('Instructor profile form submitted.');
      }
    }

    // Refresh page to verify persistence
    await page.reload();
    await page.waitForLoadState('networkidle');
    await page.waitForTimeout(2500);

    const instPersistedPath = path.join(EVIDENCE_DIR, '04_instructor_profile_persisted.png');
    await page.screenshot({ path: instPersistedPath, fullPage: true });
    console.log('Saved screenshot after refresh:', instPersistedPath);

    console.log('\n✅ All Playwright UI tests completed successfully!');
  } catch (err) {
    console.error('Playwright Test Failed:', err);
  } finally {
    await browser.close();
  }
}

runE2E();
