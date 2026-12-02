const fs = require('fs');

const controllerPath = 'admin-service/src/main/java/com/example/admin/controller/AdminController.java';
let code = fs.readFileSync(controllerPath, 'utf8');

const isCRLF = code.includes('\r\n');
code = code.replace(/\r\n/g, '\n');

// 1. Ensure MultipartFile import
if (!code.includes('import org.springframework.web.multipart.MultipartFile;')) {
    code = code.replace('import org.springframework.web.bind.annotation.*;', 'import org.springframework.web.bind.annotation.*;\nimport org.springframework.web.multipart.MultipartFile;');
}

const photoEndpoints = `
    /**
     * Upload or update authenticated admin's profile photo.
     */
    @RequestMapping(value = {"/profile/photo", "/me/photo"}, method = {RequestMethod.POST, RequestMethod.PUT}, consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AdminProfileResponse> uploadProfilePhoto(
            @RequestParam(value = "photo", required = false) MultipartFile photo,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @AuthenticationPrincipal AdminPrincipal adminPrincipal,
            HttpServletRequest httpRequest) {

        if (adminPrincipal == null || adminPrincipal.getAdminId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication token missing or invalid");
        }

        MultipartFile uploadFile = photo != null ? photo : file;
        if (uploadFile == null || uploadFile.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }

        adminProfileRateLimiter.checkLimit(adminPrincipal.getAdminId());
        return ResponseEntity.ok(adminAuthService.uploadProfilePhoto(adminPrincipal.getAdminId(), uploadFile, httpRequest));
    }

    /**
     * Delete authenticated admin's profile photo.
     */
    @DeleteMapping({"/profile/photo", "/me/photo"})
    public ResponseEntity<AdminProfileResponse> deleteProfilePhoto(
            @AuthenticationPrincipal AdminPrincipal adminPrincipal,
            HttpServletRequest httpRequest) {

        if (adminPrincipal == null || adminPrincipal.getAdminId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication token missing or invalid");
        }

        adminProfileRateLimiter.checkLimit(adminPrincipal.getAdminId());
        return ResponseEntity.ok(adminAuthService.deleteProfilePhoto(adminPrincipal.getAdminId(), httpRequest));
    }

    /**
     * Upload or update authenticated admin's cover photo.
     */
    @RequestMapping(value = {"/profile/cover-photo", "/me/cover-photo"}, method = {RequestMethod.POST, RequestMethod.PUT}, consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AdminProfileResponse> uploadCoverPhoto(
            @RequestParam(value = "coverPhoto", required = false) MultipartFile coverPhoto,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @AuthenticationPrincipal AdminPrincipal adminPrincipal,
            HttpServletRequest httpRequest) {

        if (adminPrincipal == null || adminPrincipal.getAdminId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication token missing or invalid");
        }

        MultipartFile uploadFile = coverPhoto != null ? coverPhoto : file;
        if (uploadFile == null || uploadFile.isEmpty()) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }

        adminProfileRateLimiter.checkLimit(adminPrincipal.getAdminId());
        return ResponseEntity.ok(adminAuthService.uploadCoverPhoto(adminPrincipal.getAdminId(), uploadFile, httpRequest));
    }

    /**
     * Delete authenticated admin's cover photo.
     */
    @DeleteMapping({"/profile/cover-photo", "/me/cover-photo"})
    public ResponseEntity<AdminProfileResponse> deleteCoverPhoto(
            @AuthenticationPrincipal AdminPrincipal adminPrincipal,
            HttpServletRequest httpRequest) {

        if (adminPrincipal == null || adminPrincipal.getAdminId() == null) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Authentication token missing or invalid");
        }

        adminProfileRateLimiter.checkLimit(adminPrincipal.getAdminId());
        return ResponseEntity.ok(adminAuthService.deleteCoverPhoto(adminPrincipal.getAdminId(), httpRequest));
    }
`;

if (!code.includes('uploadProfilePhoto(')) {
    const lastBraceIdx = code.lastIndexOf('}');
    code = code.substring(0, lastBraceIdx) + photoEndpoints + '\n}\n';
    console.log('Added photo and cover photo endpoints to AdminController');
}

if (isCRLF) {
    code = code.replace(/\n/g, '\r\n');
}

fs.writeFileSync(controllerPath, code, 'utf8');
console.log('AdminController.java updated successfully!');

