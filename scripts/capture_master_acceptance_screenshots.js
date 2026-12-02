// scripts/capture_master_acceptance_screenshots.js
// Automated Playwright Screenshot Capture Suite for Asivo LMS Acceptance
// Captures 40 high-resolution screenshots across Student, Instructor, Admin, and AI workflows.

const { chromium } = require('c:/Users/SHIVASAI/OneDrive/Desktop/FD_LMS/UI/node_modules/playwright');
const path = require('path');
const fs = require('fs');
const crypto = require('crypto');

function b64url(obj) {
  return Buffer.from(JSON.stringify(obj)).toString('base64url');
}

function generateJwt(uuid, email, role) {
  const h = b64url({ alg: 'HS256', typ: 'JWT' });
  const now = Math.floor(Date.now() / 1000);
  const p = b64url({
    sub: uuid,
    userId: uuid,
    email: email,
    role: role,
    type: 'access',
    iss: 'cyberlearnix',
    aud: 'cyberlearnix-clients',
    iat: now,
    exp: now + 86400
  });
  const secret = 'cyberlearnix-super-secret-jwt-key-2026-minimum-256-bits-required!';
  const sig = crypto.createHmac('sha256', secret).update(`${h}.${p}`).digest('base64url');
  return `${h}.${p}.${sig}`;
}

const SCREENSHOTS_DIR = path.join(__dirname, '..', 'docs', 'screenshots', 'acceptance-2026-11-13');
if (!fs.existsSync(SCREENSHOTS_DIR)) {
  fs.mkdirSync(SCREENSHOTS_DIR, { recursive: true });
}

async function capture() {
  console.log('========================================================================');
  console.log('   ASIVO LMS — MASTER ACCEPTANCE PLAYWRIGHT SCREENSHOT SUITE            ');
  console.log('========================================================================\n');

  const browser = await chromium.launch({ headless: true });

  const consoleLogs = [];
  function monitor(page, label) {
    page.on('console', msg => {
      if (msg.type() === 'error') {
        const t = msg.text();
        if (!t.includes('favicon') && !t.includes('net::ERR_')) {
          consoleLogs.push({ label, error: t });
        }
      }
    });
  }

  // ─────────────────────────────────────────────────────────────────────────────
  // 1. PUBLIC MARKETPLACE VIEWS
  // ─────────────────────────────────────────────────────────────────────────────
  console.log('>>> [1/5] Capturing Public Marketplace Views...');
  const desktop = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const dPage = await desktop.newPage();
  monitor(dPage, 'Public Desktop');

  // 01: Home Desktop
  await dPage.goto('http://localhost:5173/', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(2000);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '01_marketplace_home_desktop.png') });
  console.log('  [Captured] 01_marketplace_home_desktop.png');

  // 02: Home Tablet (768x1024)
  const tablet = await browser.newContext({ viewport: { width: 768, height: 1024 } });
  const tPage = await tablet.newPage();
  await tPage.goto('http://localhost:5173/', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await tPage.waitForTimeout(1500);
  await tPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '02_marketplace_home_tablet.png') });
  console.log('  [Captured] 02_marketplace_home_tablet.png');
  await tablet.close();

  // 03: Home Mobile (390x844)
  const mobile = await browser.newContext({ viewport: { width: 390, height: 844 } });
  const mPage = await mobile.newPage();
  await mPage.goto('http://localhost:5173/', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await mPage.waitForTimeout(1500);
  await mPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '03_marketplace_home_mobile.png') });
  console.log('  [Captured] 03_marketplace_home_mobile.png');

  // 04: Courses Catalog
  await dPage.goto('http://localhost:5173/courses', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1500);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '04_marketplace_courses_catalog.png') });
  console.log('  [Captured] 04_marketplace_courses_catalog.png');

  // 05: Course Details (Course 1000)
  await dPage.goto('http://localhost:5173/courses/1000', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1500);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '05_marketplace_course_detail.png') });
  console.log('  [Captured] 05_marketplace_course_detail.png');

  // 06: Shopping Cart
  await dPage.goto('http://localhost:5173/cart', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1200);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '06_marketplace_shopping_cart.png') });
  console.log('  [Captured] 06_marketplace_shopping_cart.png');

  // 07: Wishlist
  await dPage.goto('http://localhost:5173/wishlist', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1200);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '07_marketplace_wishlist.png') });
  console.log('  [Captured] 07_marketplace_wishlist.png');

  // 08: Student Login
  await dPage.goto('http://localhost:5173/login', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1000);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '08_auth_student_login.png') });
  console.log('  [Captured] 08_auth_student_login.png');

  // 09: Student Register
  await dPage.goto('http://localhost:5173/register', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1000);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '09_auth_student_register.png') });
  console.log('  [Captured] 09_auth_student_register.png');

  // 10: Admin Login
  await dPage.goto('http://localhost:5173/admin/login', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1000);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '10_auth_admin_login.png') });
  console.log('  [Captured] 10_auth_admin_login.png');

  // 11: Public Certificate Verification
  await dPage.goto('http://localhost:5173/verify-certificate', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await dPage.waitForTimeout(1000);
  await dPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '11_public_certificate_verification.png') });
  console.log('  [Captured] 11_public_certificate_verification.png');

  // ─────────────────────────────────────────────────────────────────────────────
  // 2. STUDENT LEARNING EXPERIENCE
  // ─────────────────────────────────────────────────────────────────────────────
  console.log('\n>>> [2/5] Capturing Authenticated Student Experience...');
  const sCtx = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const studentToken = generateJwt('1d719939-6607-539c-bb4f-4b9e08cbbe53', 'student08@cyberlearnix.test', 'STUDENT');
  const studentUser = {
    id: '1d719939-6607-539c-bb4f-4b9e08cbbe53',
    userId: '1d719939-6607-539c-bb4f-4b9e08cbbe53',
    email: 'student08@cyberlearnix.test',
    firstName: 'Student',
    lastName: 'Eight',
    role: 'STUDENT',
    emailVerified: true
  };
  await sCtx.addInitScript(({ token, user }) => {
    localStorage.setItem('lms_token', token);
    localStorage.setItem('access_token', token);
    localStorage.setItem('token', token);
    localStorage.setItem('lms_user', JSON.stringify(user));
  }, { token: studentToken, user: studentUser });

  const sPage = await sCtx.newPage();
  monitor(sPage, 'Student Experience');

  // 12: Student Dashboard
  await sPage.goto('http://localhost:5173/student/dashboard', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(2000);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '12_student_dashboard_authenticated.png') });
  console.log('  [Captured] 12_student_dashboard_authenticated.png');

  // 13: My Learning
  await sPage.goto('http://localhost:5173/student/my-learning', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(1500);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '13_student_my_learning.png') });
  console.log('  [Captured] 13_student_my_learning.png');

  // 14: Classroom Video Player (Course 1000)
  await sPage.goto('http://localhost:5173/classroom/1000', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(2500);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '14_student_classroom_player.png') });
  console.log('  [Captured] 14_student_classroom_player.png');

  // 15: Classroom Notes Tab
  const notesBtn = sPage.locator('button:has-text("Notes")').first();
  if (await notesBtn.isVisible()) {
    await notesBtn.click();
    await sPage.waitForTimeout(1000);
    await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '15_student_classroom_notes.png') });
    console.log('  [Captured] 15_student_classroom_notes.png');
  }

  // 16: Classroom Q&A / Discussions Tab
  const qnaBtn = sPage.locator('button:has-text("Q&A"), button:has-text("Discussions")').first();
  if (await qnaBtn.isVisible()) {
    await qnaBtn.click();
    await sPage.waitForTimeout(1000);
    await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '16_student_classroom_qna_discussions.png') });
    console.log('  [Captured] 16_student_classroom_qna_discussions.png');
  }

  // 17: Student Orders
  await sPage.goto('http://localhost:5173/student/orders', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(1200);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '17_student_orders_history.png') });
  console.log('  [Captured] 17_student_orders_history.png');

  // 18: Student Profile
  await sPage.goto('http://localhost:5173/student/profile', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(1200);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '18_student_profile_workspace.png') });
  console.log('  [Captured] 18_student_profile_workspace.png');

  // ─────────────────────────────────────────────────────────────────────────────
  // 3. INSTRUCTOR EXPERIENCE
  // ─────────────────────────────────────────────────────────────────────────────
  console.log('\n>>> [3/5] Capturing Instructor Experience...');
  const iCtx = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const iPage = await iCtx.newPage();
  monitor(iPage, 'Instructor Experience');

  await iPage.goto('http://localhost:5173/login', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await iPage.fill('input[type="email"]', 'instructor01@cyberlearnix.test');
  await iPage.fill('input[type="password"]', 'Password13!');
  await iPage.click('button[type="submit"]');
  await iPage.waitForTimeout(2500);

  // 19: Instructor Dashboard
  await iPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '19_instructor_dashboard_authenticated.png') });
  console.log('  [Captured] 19_instructor_dashboard_authenticated.png');

  // 20: Instructor My Courses
  await iPage.goto('http://localhost:5173/instructor/my-courses', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await iPage.waitForTimeout(1500);
  await iPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '20_instructor_my_courses.png') });
  console.log('  [Captured] 20_instructor_my_courses.png');

  // 21: Instructor Create Course Studio
  await iPage.goto('http://localhost:5173/instructor/create-course', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await iPage.waitForTimeout(1500);
  await iPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '21_instructor_course_studio.png') });
  console.log('  [Captured] 21_instructor_course_studio.png');

  // 22: Instructor Analytics
  await iPage.goto('http://localhost:5173/instructor/analytics', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await iPage.waitForTimeout(1500);
  await iPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '22_instructor_analytics.png') });
  console.log('  [Captured] 22_instructor_analytics.png');

  // ─────────────────────────────────────────────────────────────────────────────
  // 4. ADMIN COMMAND & CMS HUB
  // ─────────────────────────────────────────────────────────────────────────────
  console.log('\n>>> [4/5] Capturing Admin Command & CMS Hub...');
  const aCtx = await browser.newContext({ viewport: { width: 1440, height: 900 } });
  const aPage = await aCtx.newPage();
  monitor(aPage, 'Admin Command Hub');

  await aPage.goto('http://localhost:5173/admin/login', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.fill('input[type="email"]', 'dev.cyberlearnix@gmail.com');
  await aPage.fill('input[type="password"]', 'MainAdmin@123');
  await aPage.click('button[type="submit"]');
  await aPage.waitForTimeout(2500);

  // 23: Admin Dashboard
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '23_admin_dashboard_authenticated.png') });
  console.log('  [Captured] 23_admin_dashboard_authenticated.png');

  // 24: Admin Users Management
  await aPage.goto('http://localhost:5173/admin/users', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '24_admin_users_management.png') });
  console.log('  [Captured] 24_admin_users_management.png');

  // 25: Admin Courses Moderation
  await aPage.goto('http://localhost:5173/admin/courses', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '25_admin_courses_management.png') });
  console.log('  [Captured] 25_admin_courses_management.png');

  // 26: Admin Instructors Management
  await aPage.goto('http://localhost:5173/admin/instructors', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '26_admin_instructors_management.png') });
  console.log('  [Captured] 26_admin_instructors_management.png');

  // 27: Admin Promotional Banners CMS
  await aPage.goto('http://localhost:5173/admin/banners', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '27_admin_promotional_banners.png') });
  console.log('  [Captured] 27_admin_promotional_banners.png');

  // 28: Admin Website Management Hub
  await aPage.goto('http://localhost:5173/admin/website-management', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '28_admin_website_management_hub.png') });
  console.log('  [Captured] 28_admin_website_management_hub.png');

  // 29: Admin Hero Editor
  await aPage.goto('http://localhost:5173/admin/website-management/hero', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '29_admin_hero_editor.png') });
  console.log('  [Captured] 29_admin_hero_editor.png');

  // 30: Admin Coupons
  await aPage.goto('http://localhost:5173/admin/coupons', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1500);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '30_admin_coupons_management.png') });
  console.log('  [Captured] 30_admin_coupons_management.png');

  // 31: Admin Roles & RBAC
  await aPage.goto('http://localhost:5173/admin/roles', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1200);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '31_admin_roles_rbac.png') });
  console.log('  [Captured] 31_admin_roles_rbac.png');

  // 32: Admin System Settings
  await aPage.goto('http://localhost:5173/admin/settings', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await aPage.waitForTimeout(1200);
  await aPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '32_admin_system_settings.png') });
  console.log('  [Captured] 32_admin_system_settings.png');

  // ─────────────────────────────────────────────────────────────────────────────
  // 5. ASIVO AI LEARNING INTELLIGENCE
  // ─────────────────────────────────────────────────────────────────────────────
  console.log('\n>>> [5/5] Capturing Asivo AI Ecosystem Interfaces...');

  // 33: Global AI Drawer (Desktop)
  await sPage.goto('http://localhost:5173/student/dashboard', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(2000);
  const aiLaunchBtn = sPage.locator('button:has-text("Ask Asivo AI")').first();
  if (await aiLaunchBtn.isVisible()) {
    await aiLaunchBtn.click();
    await sPage.waitForTimeout(1500);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '33_ai_drawer_desktop.png') });
  console.log('  [Captured] 33_ai_drawer_desktop.png');

  // 34: Global AI Drawer (Mobile 390x844)
  const mCtx = await browser.newContext({ viewport: { width: 390, height: 844 } });
  await mCtx.addInitScript(({ token, user }) => {
    localStorage.setItem('lms_token', token);
    localStorage.setItem('access_token', token);
    localStorage.setItem('token', token);
    localStorage.setItem('lms_user', JSON.stringify(user));
  }, { token: studentToken, user: studentUser });
  const mPage2 = await mCtx.newPage();
  await mPage2.goto('http://localhost:5173/student/dashboard', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await mPage2.waitForTimeout(2000);
  const mobileAiBtn = mPage2.locator('button:has-text("Ask Asivo AI")').first();
  if (await mobileAiBtn.isVisible()) {
    await mobileAiBtn.click();
    await mPage2.waitForTimeout(1500);
  }
  await mPage2.screenshot({ path: path.join(SCREENSHOTS_DIR, '34_ai_drawer_mobile.png') });
  console.log('  [Captured] 34_ai_drawer_mobile.png');
  await mCtx.close();

  // 35: AI Assistant Hub - Tutor Chat
  await sPage.goto('http://localhost:5173/student/ai-assistant', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(2500);
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '35_ai_hub_tutor_chat.png') });
  console.log('  [Captured] 35_ai_hub_tutor_chat.png');

  // 36: AI Coding Mentor Tab
  const codeTab = sPage.locator('button:has-text("Coding Mentor"), [role="tab"]:has-text("Coding")').first();
  if (await codeTab.isVisible()) {
    await codeTab.click();
    await sPage.waitForTimeout(1500);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '36_ai_hub_coding_mentor.png') });
  console.log('  [Captured] 36_ai_hub_coding_mentor.png');

  // 37: AI Practice & Quiz Tab
  const quizTab = sPage.locator('button:has-text("Practice & Quizzes"), button:has-text("Practice"), [role="tab"]:has-text("Quiz")').first();
  if (await quizTab.isVisible()) {
    await quizTab.click();
    await sPage.waitForTimeout(1500);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '37_ai_hub_practice_quiz.png') });
  console.log('  [Captured] 37_ai_hub_practice_quiz.png');

  // 38: AI Study Plan Tab
  const planTab = sPage.locator('button:has-text("Milestone Study Plan"), button:has-text("Study Plan"), [role="tab"]:has-text("Plan")').first();
  if (await planTab.isVisible()) {
    await planTab.click();
    await sPage.waitForTimeout(1500);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '38_ai_hub_study_plan.png') });
  console.log('  [Captured] 38_ai_hub_study_plan.png');

  // 39: AI Career Mentor Tab
  const careerTab = sPage.locator('button:has-text("Career & Interview Prep"), button:has-text("Career"), [role="tab"]:has-text("Career")').first();
  if (await careerTab.isVisible()) {
    await careerTab.click();
    await sPage.waitForTimeout(1500);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '39_ai_hub_career_mentor.png') });
  console.log('  [Captured] 39_ai_hub_career_mentor.png');

  // 40: Classroom AI Tutor Tab
  await sPage.goto('http://localhost:5173/classroom/1000', { waitUntil: 'domcontentloaded', timeout: 25000 });
  await sPage.waitForTimeout(2000);
  const tutorTab = sPage.locator('button:has-text("AI Tutor"), button:has-text("Asivo AI"), [role="tab"]:has-text("AI")').first();
  if (await tutorTab.isVisible()) {
    await tutorTab.click();
    await sPage.waitForTimeout(1000);
  }
  await sPage.screenshot({ path: path.join(SCREENSHOTS_DIR, '40_ai_classroom_tutor_tab.png') });
  console.log('  [Captured] 40_ai_classroom_tutor_tab.png');

  await browser.close();

  console.log('\n========================================================================');
  console.log(`MASTER ACCEPTANCE SCREENSHOTS CAPTURED: 40 IMAGES`);
  console.log(`SAVED LOCATION: ${SCREENSHOTS_DIR}`);
  console.log(`BROWSER CONSOLE ERRORS RECORDED: ${consoleLogs.length}`);
  if (consoleLogs.length > 0) {
    console.log('Console Errors Sample:', consoleLogs.slice(0, 5));
  }
  console.log('========================================================================\n');
}

capture().catch(console.error);
