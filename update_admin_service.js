const fs = require('fs');

const servicePath = 'admin-service/src/main/java/com/example/admin/service/AdminAuthService.java';
let code = fs.readFileSync(servicePath, 'utf8');

// Normalize to LF for easy replacement
const isCRLF = code.includes('\r\n');
code = code.replace(/\r\n/g, '\n');

// 1. Add googleDriveService dependency
const targetField = 'private final OtpService otpService;';
if (!code.includes('private final GoogleDriveService googleDriveService;')) {
    if (!code.includes(targetField)) {
        console.error('Target field not found');
        process.exit(1);
    }
    code = code.replace(targetField, targetField + '\n    private final GoogleDriveService googleDriveService;');
    console.log('Added googleDriveService field');
}

// 2. Add coverPhoto and mobileNumber to updateProfile
const targetProfileBlock = `        if (request.getProfilePhoto() != null) {
            admin.setProfilePhoto(request.getProfilePhoto().trim());
            updatedFields.add("profilePhoto");
        }`;

const replacementProfileBlock = `        if (request.getProfilePhoto() != null) {
            admin.setProfilePhoto(request.getProfilePhoto().trim());
            updatedFields.add("profilePhoto");
        }

        if (request.getCoverPhoto() != null) {
            admin.setCoverPhoto(request.getCoverPhoto().trim());
            updatedFields.add("coverPhoto");
        }

        if (request.getMobileNumber() != null) {
            admin.setMobileNumber(sanitizeInput(request.getMobileNumber()));
            updatedFields.add("mobileNumber");
        }`;

if (!code.includes('updatedFields.add("coverPhoto");')) {
    if (!code.includes(targetProfileBlock)) {
        console.error('Target profile block not found');
        process.exit(1);
    }
    code = code.replace(targetProfileBlock, replacementProfileBlock);
    console.log('Added coverPhoto and mobileNumber to updateProfile');
}

// 3. Add coverPhoto and mobileNumber to mapToAdminInfo
const targetMapBlock = `                .profilePhoto(admin.getProfilePhoto())
                .preferredLanguage(admin.getPreferredLanguage())`;

const replacementMapBlock = `                .profilePhoto(admin.getProfilePhoto())
                .coverPhoto(admin.getCoverPhoto())
                .mobileNumber(admin.getMobileNumber())
                .preferredLanguage(admin.getPreferredLanguage())`;

if (!code.includes('.coverPhoto(admin.getCoverPhoto())')) {
    if (!code.includes(targetMapBlock)) {
        console.error('Target map block not found');
        process.exit(1);
    }
    code = code.replace(targetMapBlock, replacementMapBlock);
    console.log('Added coverPhoto and mobileNumber to mapToAdminInfo');
}

// 4. Add methods: uploadProfilePhoto, deleteProfilePhoto, uploadCoverPhoto, deleteCoverPhoto
const helperMethods = `
    public AdminProfileResponse uploadProfilePhoto(UUID adminId,
                                                   org.springframework.web.multipart.MultipartFile file,
                                                   HttpServletRequest httpRequest) {
        validateImageFile(file);
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        String photoUrl = googleDriveService.uploadFile(file);
        admin.setProfilePhoto(photoUrl);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_UPLOADED: " + photoUrl);

        return AdminProfileResponse.builder()
                .success(true)
                .message("Profile photo uploaded successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse deleteProfilePhoto(UUID adminId,
                                                   HttpServletRequest httpRequest) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        admin.setProfilePhoto(null);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_DELETED");

        return AdminProfileResponse.builder()
                .success(true)
                .message("Profile photo deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse uploadCoverPhoto(UUID adminId,
                                                 org.springframework.web.multipart.MultipartFile file,
                                                 HttpServletRequest httpRequest) {
        validateImageFile(file);
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        String coverUrl = googleDriveService.uploadFile(file);
        admin.setCoverPhoto(coverUrl);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_UPLOADED: " + coverUrl);

        return AdminProfileResponse.builder()
                .success(true)
                .message("Cover photo uploaded successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    public AdminProfileResponse deleteCoverPhoto(UUID adminId,
                                                 HttpServletRequest httpRequest) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));

        admin.setCoverPhoto(null);
        Admin savedAdmin = adminRepository.save(admin);

        String ipAddress = extractClientIp(httpRequest);
        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null
                ? httpRequest.getHeader("User-Agent") : "Unknown Device";
        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_DELETED");

        return AdminProfileResponse.builder()
                .success(true)
                .message("Cover photo deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .data(AdminProfileResponse.DataInfo.builder()
                        .admin(mapToAdminInfo(savedAdmin))
                        .ipAddress(ipAddress)
                        .device(device)
                        .build())
                .build();
    }

    private void validateImageFile(org.springframework.web.multipart.MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is required and cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/") && !contentType.equals("application/octet-stream"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Only image files (JPEG, PNG, WebP) are allowed");
        }
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File size exceeds 10MB limit");
        }
    }
`;

if (!code.includes('uploadProfilePhoto(UUID adminId,')) {
    // Insert before the last closing brace
    const lastBraceIdx = code.lastIndexOf('}');
    code = code.substring(0, lastBraceIdx) + helperMethods + '\n}\n';
    console.log('Added photo and cover-photo upload/delete methods');
}

if (isCRLF) {
    code = code.replace(/\n/g, '\r\n');
}

fs.writeFileSync(servicePath, code, 'utf8');
console.log('AdminAuthService.java updated successfully!');

