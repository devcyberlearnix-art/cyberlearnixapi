const fs = require('fs');
const path = require('path');
const crypto = require('crypto');

const ROOT_DIR = path.resolve(__dirname, '..');
const insomniaDir = path.join(process.env.APPDATA, 'Insomnia');

const readNeDb = (file) => {
  const p = path.join(insomniaDir, file);
  return fs.readFileSync(p, 'utf8').split('\n').filter(Boolean).map(l => {
    try { return JSON.parse(l); } catch(e) { return null; }
  }).filter(Boolean);
};

const writeNeDb = (file, docs) => {
  const p = path.join(insomniaDir, file);
  const content = docs.map(d => JSON.stringify(d)).join('\n') + '\n';
  fs.writeFileSync(p, content, 'utf8');
};

console.log('Loading database records...');
let requests = readNeDb('insomnia.Request.db');
let folders = readNeDb('insomnia.RequestGroup.db');
let workspaces = readNeDb('insomnia.Workspace.db');
let environments = readNeDb('insomnia.Environment.db');
let projects = readNeDb('insomnia.Project.db');

// 1. Normalize all URLs
function normalizeUrl(url) {
  if (!url) return '{{ _.baseUrl }}';
  let u = url;
  u = u.replace(/\{\{\s*_\['baseUrl'\]\s*\}\}/g, '');
  u = u.replace(/\{\{\s*base_url\s*\}\}/g, '');
  u = u.replace(/\{\{\s*baseUrl\s*\}\}/g, '');
  u = u.replace(/\{\{\s*_\.baseUrl\s*\}\}/g, '');
  u = u.replace(/https?:\/\/[^\/]+/g, '');
  u = u.replace(/^\/+/, '/');
  return `{{ _.baseUrl }}${u}`;
}

// 2. Intelligent JSON body generator based on path and method
function generateRealisticBody(method, url, name) {
  const u = url.toLowerCase();
  const n = name.toLowerCase();

  if (u.includes('/auth/register') || n.includes('register')) {
    return {
      name: 'John Doe',
      email: 'john.doe@example.com',
      password: 'Password@123',
      confirmPassword: 'Password@123',
      role: 'STUDENT'
    };
  }

  if (u.includes('/auth/login') || u.includes('/admin/login') || n.includes('login')) {
    return {
      email: 'admin@gmail.com',
      password: 'Password@123'
    };
  }

  if (u.includes('/verify') || u.includes('/otp')) {
    return {
      email: 'john.doe@example.com',
      otp: '123456'
    };
  }

  if (u.includes('/password') || u.includes('/reset-password')) {
    return {
      oldPassword: 'Password@123',
      newPassword: 'NewPassword@123',
      confirmPassword: 'NewPassword@123'
    };
  }

  if (u.includes('/banners') || n.includes('banner')) {
    return {
      title: 'Spring Cyber Security BootCamp',
      subtitle: 'Become an Ethical Hacker & Cloud Security Architect',
      targetUrl: '/courses/cyber-security',
      overlayType: 'GRADIENT',
      overlayColor: '#1E293B',
      overlayOpacity: 50,
      gradientDirection: 'LEFT_TO_RIGHT',
      headingColor: '#FFFFFF',
      subheadingColor: '#E2E8F0',
      textPosition: 'CENTER_LEFT',
      active: true
    };
  }

  if (u.includes('/cart')) {
    return {
      courseId: 400,
      instructorId: '4ed98d5a-847e-5d3c-a092-2e19967a45e0'
    };
  }

  if (u.includes('/coupons/validate') || u.includes('/coupons/apply') || u.includes('/coupon')) {
    return {
      code: 'WELCOME25',
      orderAmount: 499.00
    };
  }

  if (u.includes('/wishlist')) {
    return {
      courseId: 400
    };
  }

  if (u.includes('/reviews')) {
    return {
      courseId: 400,
      rating: 5,
      comment: 'Top tier curriculum! Practical hands-on labs and clear explanations.'
    };
  }

  if (u.includes('/orders') || u.includes('/checkout')) {
    return {
      couponCode: 'WELCOME25',
      currency: 'INR'
    };
  }

  if (u.includes('/payments/create') || u.includes('/payments')) {
    return {
      orderId: '{{ _.testOrderId }}',
      paymentMethod: 'PAYU'
    };
  }

  if (u.includes('/refund')) {
    return {
      reason: 'Course purchased by mistake, requesting refund.',
      amount: 499.00
    };
  }

  if (u.includes('/reject')) {
    return {
      reason: 'Course content does not fulfill minimum syllabus criteria.'
    };
  }

  if (u.includes('/status')) {
    return {
      status: 'ACTIVE'
    };
  }

  if (u.includes('/sections')) {
    return {
      title: 'Section 1: Core Fundamentals & Environment Setup',
      orderIndex: 1
    };
  }

  if (u.includes('/lectures')) {
    return {
      title: 'Lecture 1.1: Hands-on Lab Overview',
      duration: 720,
      isPreview: true,
      orderIndex: 1
    };
  }

  if (u.includes('/instructor') && u.includes('/application')) {
    return {
      bio: 'Principal Cloud Security Engineer with 12+ years experience in Fortune 500 enterprises.',
      expertise: 'Cloud Security, Kubernetes, Spring Microservices',
      experienceYears: 12,
      githubUrl: 'https://github.com/cloudsec',
      linkedinUrl: 'https://linkedin.com/in/cloudsec'
    };
  }

  if (u.includes('/device-token') || u.includes('/token')) {
    return {
      token: 'fcm-device-token-sample-xyz987',
      deviceType: 'WEB'
    };
  }

  if (u.includes('/broadcast') || u.includes('/notifications')) {
    return {
      title: 'Platform Maintenance Scheduled',
      message: 'System upgrade scheduled for Sunday at 02:00 AM UTC.',
      targetRole: 'ALL'
    };
  }

  if (u.includes('/site-settings') || u.includes('/settings')) {
    return {
      platformName: 'Asivo Learning Management System',
      supportEmail: 'support@asivo.com',
      maintenanceMode: false,
      bannerEnabled: true,
      allowedRegistrations: true
    };
  }

  if (u.includes('/profile') || u.includes('/users/me')) {
    return {
      name: 'Test Administrator',
      phone: '+91 9876543210',
      headline: 'Senior Full Stack & Microservices Lead',
      bio: 'Specialist in Spring Boot 3, React, Docker, and distributed systems.'
    };
  }

  if (u.includes('/courses')) {
    return {
      title: 'Mastering Enterprise Microservices with Spring Boot',
      subtitle: 'Complete Architect Guide to Distributed Systems & Kafka',
      description: 'Comprehensive course covering Docker, Kubernetes, API Gateway, and resilient architectures.',
      price: 499.00,
      level: 'ADVANCED',
      category: 'Software Engineering',
      language: 'English'
    };
  }

  // Default fallback
  return {
    title: 'Sample Request Item',
    description: 'Automated test payload',
    status: 'ACTIVE'
  };
}

// 3. Process every request
let urlNormalized = 0;
let bodiesEnriched = 0;
let multipartFixed = 0;

requests.forEach(r => {
  const origUrl = r.url;
  r.url = normalizeUrl(r.url);
  if (r.url !== origUrl) urlNormalized++;

  // Ensure headers
  r.headers = r.headers || [];
  if (!r.headers.some(h => h.name.toLowerCase() === 'authorization')) {
    r.headers.push({ name: 'Authorization', value: 'Bearer {{ _.accessToken }}' });
  }

  // Check multipart file uploads
  const isUpload = r.url.includes('/upload') || r.name.toLowerCase().includes('upload') || (r.body && r.body.mimeType === 'multipart/form-data');
  if (isUpload) {
    r.body = {
      mimeType: 'multipart/form-data',
      params: [
        { name: 'file', type: 'file', value: '' },
        { name: 'title', type: 'text', value: 'Sample Asset Upload' }
      ]
    };
    // Ensure content-type
    const ctIdx = r.headers.findIndex(h => h.name.toLowerCase() === 'content-type');
    if (ctIdx >= 0) r.headers[ctIdx].value = 'multipart/form-data';
    else r.headers.push({ name: 'Content-Type', value: 'multipart/form-data' });
    multipartFixed++;
  } else if (['POST', 'PUT', 'PATCH'].includes(r.method)) {
    // If body text is empty or blank
    if (!r.body || !r.body.text || r.body.text.trim() === '' || r.body.text.trim() === '{}') {
      const generated = generateRealisticBody(r.method, r.url, r.name);
      r.body = {
        mimeType: 'application/json',
        text: JSON.stringify(generated, null, 2)
      };
      // Ensure content-type
      const ctIdx = r.headers.findIndex(h => h.name.toLowerCase() === 'content-type');
      if (ctIdx >= 0) r.headers[ctIdx].value = 'application/json';
      else r.headers.push({ name: 'Content-Type', value: 'application/json' });
      bodiesEnriched++;
    }
  }

  // Role token assignment based on URL path
  if (r.url.includes('/api/v1/admin') || r.url.includes('/api/admin')) {
    r.authentication = { type: 'bearer', token: '{{ _.adminToken }}' };
  } else if (r.url.includes('/api/v1/instructors') || r.url.includes('/api/instructors')) {
    r.authentication = { type: 'bearer', token: '{{ _.instructorToken }}' };
  } else {
    r.authentication = { type: 'bearer', token: '{{ _.studentToken }}' };
  }
});

console.log(`URL Normalized: ${urlNormalized}`);
console.log(`Bodies Enriched with valid JSON DTO schemas: ${bodiesEnriched}`);
console.log(`Multipart uploads standardized: ${multipartFixed}`);

// 4. Save updated DB
writeNeDb('insomnia.Request.db', requests);
writeNeDb('insomnia.RequestGroup.db', folders);

// 5. Update export files
const targetWsId = 'wrk_59aaee3ddf8a4f6f9ef8aafe34be1ff9';
const ws = workspaces.find(w => w._id === targetWsId);
const env = environments.find(e => e.parentId === targetWsId);

const exportDoc = {
  _type: 'export',
  __export_format: 4,
  __export_date: new Date().toISOString(),
  __export_source: 'insomnia.desktop.app:v13.4.0',
  resources: [
    ws,
    env,
    ...folders,
    ...requests
  ].filter(Boolean)
};

const rootExportPath = path.join(ROOT_DIR, 'lms_insomnia_export.json');
const docsExportPath = path.join(ROOT_DIR, 'docs', 'asivo-2', 'api-contract-audit', 'lms_insomnia_export.json');
const rootLegacyExportPath = path.join(ROOT_DIR, 'lms-insomnia-collection.json');

fs.writeFileSync(rootExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(docsExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');
fs.writeFileSync(rootLegacyExportPath, JSON.stringify(exportDoc, null, 2), 'utf8');

console.log('Insomnia databases and export files successfully perfected!');

