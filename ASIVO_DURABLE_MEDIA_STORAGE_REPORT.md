# ASIVO LMS — DURABLE MEDIA STORAGE REPORT
## Eliminating Ephemeral Container File Storage with Host Bind Mounts
**Services Affected:** `admin-service` (Port 8087) & `user-service` (Port 8091)  
**Configuration File:** `docker/compose.yml` | **Host Path:** `c:/Users/SHIVASAI/OneDrive/Desktop/LMS/uploads`

---

### 1. Vulnerability Analysis

Both `admin-service` and `user-service` handle persistent binary file uploads:
- `admin-service` (`CmsMediaService`): Uploads CMS banners, landing page assets, and logos to `uploads/cms/`.
- `user-service` (`DocumentStorageService`): Uploads instructor resumes, government IDs, and certificates to `uploads/instructor-applications/`.

In the original `docker/compose.yml`, neither service had volume mounts for `/app/uploads`. Any uploaded file was stored in the container's temporary read-write layer. Whenever a container was restarted with `docker compose up --build` or recreated after a server reboot, the ephemeral layer was discarded, permanently deleting uploaded assets.

---

### 2. Implementation Remediation

1. Created directory `uploads/cms` alongside `uploads/instructor-applications` on the host filesystem.
2. Updated `docker/compose.yml` under both `user-service` and `admin-service`:
   ```yaml
   user-service:
     ...
     volumes:
       - ../uploads:/app/uploads
     restart: unless-stopped

   admin-service:
     ...
     volumes:
       - ../uploads:/app/uploads
     restart: unless-stopped
   ```
3. Verified mount configuration via Docker engine inspection:
   ```json
   [
     {
       "Type": "bind",
       "Source": "C:/Users/SHIVASAI/OneDrive/Desktop/LMS/uploads",
       "Destination": "/app/uploads",
       "Mode": "rw",
       "RW": true,
       "Propagation": "rprivate"
     }
   ]
   ```

---

### 3. Verification & Recreation Test Evidence

1. **Upload Execution:**
   - `POST /api/v1/admin/media/upload` with test GIF image.
   - Status: `200 OK`
   - File URL returned: `/api/v1/public/media/bac09dc7-223f-4cb2-8d3d-aaadceba1f9b_persistence_test.gif`
   - Host file verified on Windows disk at:
     `C:/Users/SHIVASAI/OneDrive/Desktop/LMS/uploadscmsac09dc7-223f-4cb2-8d3d-aaadceba1f9b_persistence_test.gif`

2. **Container Recreation:**
   - Executed: `docker compose -p lms -f docker/compose.yml up -d --force-recreate --no-deps admin-service`
   - Previous container destroyed and new container instantiated.

3. **Public Access Verification Post-Recreation:**
   - `GET /api/v1/public/media/bac09dc7-223f-4cb2-8d3d-aaadceba1f9b_persistence_test.gif`
   - Status: `200 OK` (Content-Type: `image/gif`)
   - Host file exists after restart: `true`
