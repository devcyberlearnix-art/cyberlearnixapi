import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';
import { execSync } from 'child_process';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);
const ROOT_DIR = path.resolve(__dirname, '..');

const GATEWAY_URL = 'http://localhost:8079';
const ADMIN_EMAIL = 'dev.cyberlearnix@gmail.com';
const ADMIN_PASSWORD = 'MainAdmin@123';

async function main() {
    console.log('================================================================');
    console.log('   ASIVO LMS — IMAGE STORAGE & UPLOAD ARCHITECTURE E2E AUDIT    ');
    console.log('================================================================\n');

    const results = [];
    function record(name, pass, details) {
        results.push({ name, pass, details });
        const icon = pass ? '✅ PASS' : '❌ FAIL';
        console.log(`[${icon}] ${name}: ${details}`);
    }

    let token = null;

    // STEP 1: Admin Authentication
    try {
        const loginRes = await fetch(`${GATEWAY_URL}/api/v1/auth/login`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ email: ADMIN_EMAIL, password: ADMIN_PASSWORD })
        });
        const loginData = await loginRes.json();
        token = loginData?.authentication?.accessToken;
        if (!token) throw new Error('No access token returned: ' + JSON.stringify(loginData));
        record('ADMIN_AUTH', true, `Obtained JWT for ${ADMIN_EMAIL} (${token.substring(0, 20)}...)`);
    } catch (e) {
        record('ADMIN_AUTH', false, e.message);
        process.exit(1);
    }

    const headers = { 'Authorization': `Bearer ${token}` };

    // STEP 2: Validate Corrupted File (Magic Bytes Check)
    try {
        const fakeFile = fs.readFileSync(path.join(ROOT_DIR, 'test-fixtures', 'corrupted_fake.png'));
        const form = new FormData();
        form.append('file', new Blob([fakeFile], { type: 'image/png' }), 'corrupted_fake.png');

        const res = await fetch(`${GATEWAY_URL}/api/v1/admin/banners/validate-image`, {
            method: 'POST',
            headers,
            body: form
        });
        const json = await res.json();
        const valid = json?.data?.valid;
        if (valid === false) {
            record('VALIDATION_MAGIC_BYTES_REJECTION', true, `Correctly rejected fake file: ${json.data.errorMessage}`);
        } else {
            record('VALIDATION_MAGIC_BYTES_REJECTION', false, `Expected rejection, got: ${JSON.stringify(json)}`);
        }
    } catch (e) {
        record('VALIDATION_MAGIC_BYTES_REJECTION', false, e.message);
    }

    // STEP 3: Validate Non-16:9 Aspect Ratio (1200x1200)
    try {
        const squareFile = fs.readFileSync(path.join(ROOT_DIR, 'test-fixtures', 'invalid_aspect_banner.png'));
        const form = new FormData();
        form.append('file', new Blob([squareFile], { type: 'image/png' }), 'invalid_aspect_banner.png');

        const res = await fetch(`${GATEWAY_URL}/api/v1/admin/banners/validate-image`, {
            method: 'POST',
            headers,
            body: form
        });
        const json = await res.json();
        const valid = json?.data?.valid;
        if (valid === false && json?.data?.errorMessage?.includes('16:9')) {
            record('VALIDATION_ASPECT_RATIO_REJECTION', true, `Rejected non-16:9 image (1200x1200): ${json.data.errorMessage}`);
        } else {
            record('VALIDATION_ASPECT_RATIO_REJECTION', false, `Expected 16:9 rejection, got: ${JSON.stringify(json)}`);
        }
    } catch (e) {
        record('VALIDATION_ASPECT_RATIO_REJECTION', false, e.message);
    }

    // STEP 4: Validate Valid 16:9 Image (1920x1080)
    try {
        const validFile = fs.readFileSync(path.join(ROOT_DIR, 'test-fixtures', 'valid_16x9_banner.png'));
        const form = new FormData();
        form.append('file', new Blob([validFile], { type: 'image/png' }), 'valid_16x9_banner.png');

        const res = await fetch(`${GATEWAY_URL}/api/v1/admin/banners/validate-image`, {
            method: 'POST',
            headers,
            body: form
        });
        const json = await res.json();
        if (json?.data?.valid === true && json?.data?.aspectRatio === '16:9' && json?.data?.width === 1920 && json?.data?.height === 1080) {
            record('VALIDATION_VALID_16x9_APPROVAL', true, `Accepted 1920x1080 16:9 image: width=${json.data.width}, height=${json.data.height}, ratio=${json.data.aspectRatio}`);
        } else {
            record('VALIDATION_VALID_16x9_APPROVAL', false, `Failed valid check: ${JSON.stringify(json)}`);
        }
    } catch (e) {
        record('VALIDATION_VALID_16x9_APPROVAL', false, e.message);
    }

    // STEP 5: Banner Image Upload
    let bannerFileUrl = null;
    let bannerFileName = null;
    try {
        const validFile = fs.readFileSync(path.join(ROOT_DIR, 'test-fixtures', 'valid_16x9_banner.png'));
        const form = new FormData();
        form.append('file', new Blob([validFile], { type: 'image/png' }), 'valid_16x9_banner.png');
        form.append('imageType', 'desktop');

        const res = await fetch(`${GATEWAY_URL}/api/v1/admin/banners/upload-image`, {
            method: 'POST',
            headers,
            body: form
        });
        const json = await res.json();
        bannerFileUrl = json?.data?.imageUrl || json?.data?.url;
        if (json.success && bannerFileUrl && bannerFileUrl.startsWith('/api/v1/public/media/')) {
            bannerFileName = bannerFileUrl.substring(bannerFileUrl.lastIndexOf('/') + 1);
            record('BANNER_IMAGE_UPLOAD', true, `Uploaded banner successfully: ${bannerFileUrl} (width=${json.data.width}, height=${json.data.height})`);
        } else {
            record('BANNER_IMAGE_UPLOAD', false, `Upload response invalid: ${JSON.stringify(json)}`);
        }
    } catch (e) {
        record('BANNER_IMAGE_UPLOAD', false, e.message);
    }

    // STEP 6: Hero Image Upload
    let heroFileUrl = null;
    let heroFileName = null;
    try {
        const validFile = fs.readFileSync(path.join(ROOT_DIR, 'test-fixtures', 'valid_16x9_banner.png'));
        const form = new FormData();
        form.append('file', new Blob([validFile], { type: 'image/png' }), 'hero_curriculum_banner.png');
        form.append('imageType', 'desktop');

        const res = await fetch(`${GATEWAY_URL}/api/v1/admin/landing-page/hero/image`, {
            method: 'POST',
            headers,
            body: form
        });
        const json = await res.json();
        heroFileUrl = json?.data?.url || json?.data?.imageUrl;
        if (json.success && heroFileUrl && heroFileUrl.startsWith('/api/v1/public/media/')) {
            heroFileName = heroFileUrl.substring(heroFileUrl.lastIndexOf('/') + 1);
            record('HERO_IMAGE_UPLOAD', true, `Uploaded hero image successfully: ${heroFileUrl}`);
        } else {
            record('HERO_IMAGE_UPLOAD', false, `Hero upload failed: ${JSON.stringify(json)}`);
        }
    } catch (e) {
        record('HERO_IMAGE_UPLOAD', false, e.message);
    }

    // STEP 7: Public Image Delivery via API Gateway
    try {
        const res = await fetch(`${GATEWAY_URL}${bannerFileUrl}`);
        const cType = res.headers.get('content-type');
        const cLength = res.headers.get('content-length');
        const cControl = res.headers.get('cache-control');
        const buf = await res.arrayBuffer();

        if (res.status === 200 && cType === 'image/png' && buf.byteLength > 1000) {
            record('PUBLIC_IMAGE_DELIVERY_GATEWAY', true, `Delivered ${bannerFileUrl} -> 200 OK (${buf.byteLength} bytes, content-type=${cType}, cache-control=${cControl})`);
        } else {
            record('PUBLIC_IMAGE_DELIVERY_GATEWAY', false, `Status ${res.status}, size ${buf.byteLength}, type ${cType}`);
        }
    } catch (e) {
        record('PUBLIC_IMAGE_DELIVERY_GATEWAY', false, e.message);
    }

    // STEP 8: Host Disk Physical File Verification
    try {
        const hostFilePath = path.join(ROOT_DIR, 'uploads', 'cms', bannerFileName);
        if (fs.existsSync(hostFilePath)) {
            const stat = fs.statSync(hostFilePath);
            record('PHYSICAL_DISK_STORAGE', true, `Verified file on host disk at: ${hostFilePath} (${stat.size} bytes)`);
        } else {
            record('PHYSICAL_DISK_STORAGE', false, `File not found on host disk: ${hostFilePath}`);
        }
    } catch (e) {
        record('PHYSICAL_DISK_STORAGE', false, e.message);
    }

    // STEP 9: Database Persistence Verification (PostgreSQL)
    try {
        const psqlCmd = `docker exec -i cyberlearnix-postgres psql -U cyberlearnix -d lms_admin_db -t -A -c "SELECT COUNT(*) FROM cms_media_assets WHERE file_url = '${bannerFileUrl}';"`;
        const count = execSync(psqlCmd).toString().trim();
        if (parseInt(count, 10) >= 1) {
            record('POSTGRES_DB_PERSISTENCE', true, `Asset record found in cms_media_assets (count=${count})`);
        } else {
            record('POSTGRES_DB_PERSISTENCE', false, `No DB record found for ${bannerFileUrl}`);
        }
    } catch (e) {
        record('POSTGRES_DB_PERSISTENCE', false, e.message);
    }

    // STEP 10: Phase 8 EclipseLink Runtime Provider Verification
    try {
        const logs = execSync('docker logs cyberlearnix-admin-service', { maxBuffer: 30 * 1024 * 1024 }).toString();
        const hasEclipseLink = logs.includes('Eclipse Persistence Services - 4.0.4');
        const hasHibernateOrm = logs.includes('org.hibernate.orm') || logs.includes('Hibernate ORM core version');
        if (hasEclipseLink && !hasHibernateOrm) {
            record('ECLIPSELINK_JPA_PROVIDER_VERIFICATION', true, 'EclipseLink 4.0.4 confirmed active; Hibernate ORM strictly absent from logs.');
        } else {
            record('ECLIPSELINK_JPA_PROVIDER_VERIFICATION', false, `EclipseLink active: ${hasEclipseLink}, Hibernate active: ${hasHibernateOrm}`);
        }
    } catch (e) {
        record('ECLIPSELINK_JPA_PROVIDER_VERIFICATION', false, e.message);
    }

    // STEP 11: Container Durability & Survival across Restarts
    console.log('\n--- Testing Container Recreation Durability ---');
    try {
        console.log('Restarting cyberlearnix-admin-service...');
        execSync('docker restart cyberlearnix-admin-service');
        console.log('Waiting for container to become healthy (polling actuator/health)...');
        let healthy = false;
        for (let attempt = 0; attempt < 18; attempt++) {
            await new Promise(r => setTimeout(r, 2000));
            try {
                const healthRes = await fetch('http://localhost:8087/actuator/health');
                if (healthRes.ok) {
                    const healthJson = await healthRes.json();
                    if (healthJson?.status === 'UP') {
                        healthy = true;
                        break;
                    }
                }
            } catch (_) {}
        }

        if (!healthy) {
            throw new Error('Admin service did not become healthy within 36 seconds of restart');
        }

        // Re-request image via Gateway
        const res = await fetch(`${GATEWAY_URL}${bannerFileUrl}`);
        const buf = await res.arrayBuffer();
        if (res.status === 200 && buf.byteLength > 1000) {
            record('CONTAINER_RECREATION_DURABILITY', true, `Image persisted across restart and served via Gateway: 200 OK (${buf.byteLength} bytes)`);
        } else {
            record('CONTAINER_RECREATION_DURABILITY', false, `Image failed to load after restart. Status: ${res.status}`);
        }
    } catch (e) {
        record('CONTAINER_RECREATION_DURABILITY', false, e.message);
    }

    console.log('\n================================================================');
    const passed = results.filter(r => r.pass).length;
    const total = results.length;
    console.log(`SUMMARY: ${passed}/${total} TESTS PASSED`);
    console.log('================================================================\n');

    if (passed === total) {
        process.exit(0);
    } else {
        process.exit(1);
    }
}

main().catch(e => {
    console.error('Fatal execution error:', e);
    process.exit(1);
});

