const fs = require('fs');
const path = 'C:/Users/SHIVASAI/OneDrive/Desktop/LMS/admin-service/src/main/java/com/example/admin/service/AdminAuthService.java';
let content = fs.readFileSync(path, 'utf8');

// 1. Inject GoogleDriveService
const targetField = '    private final OtpService otpService;\r\n    private String otp;';
const replField = '    private final OtpService otpService;\r\n    private final GoogleDriveService googleDriveService;\r\n    private String otp;';
if (!content.includes(targetField)) {
  console.error('targetField not found');
  process.exit(1);
}
content = content.replace(targetField, replField);

// 2. Add coverPhoto and mobileNumber to updateProfile
const targetProfilePhoto = '        if (request.getProfilePhoto() != null) {\r\n            admin.setProfilePhoto(request.getProfilePhoto().trim());\r\n            updatedFields.add("profilePhoto");\r\n        }';
const replProfilePhoto = [
  '        if (request.getProfilePhoto() != null) {',
  '            admin.setProfilePhoto(request.getProfilePhoto().trim());',
  '            updatedFields.add("profilePhoto");',
  '        }',
  '',
  '        if (request.getCoverPhoto() != null) {',
  '            admin.setCoverPhoto(request.getCoverPhoto().trim());',
  '            updatedFields.add("coverPhoto");',
  '        }',
  '',
  '        if (request.getMobileNumber() != null && !request.getMobileNumber().trim().isEmpty()) {',
  '            admin.setMobileNumber(request.getMobileNumber().trim());',
  '            updatedFields.add("mobileNumber");',
  '        }'
].join('\r\n');
if (!content.includes(targetProfilePhoto)) {
  console.error('targetProfilePhoto not found');
  process.exit(1);
}
content = content.replace(targetProfilePhoto, replProfilePhoto);

// 3. Update mapToAdminInfo
const targetMap = '                .profilePhoto(admin.getProfilePhoto())\r\n                .preferredLanguage(admin.getPreferredLanguage())';
const replMap = '                .profilePhoto(admin.getProfilePhoto())\r\n                .coverPhoto(admin.getCoverPhoto())\r\n                .mobileNumber(admin.getMobileNumber())\r\n                .preferredLanguage(admin.getPreferredLanguage())';
if (!content.includes(targetMap)) {
  console.error('targetMap not found');
  process.exit(1);
}
content = content.replace(targetMap, replMap);

// 4. Add image upload / remove methods before sanitizeInput
const targetSanitize = '    private String sanitizeInput(String input) {';
const methodsToAdd = [
  '    public AdminProfileResponse uploadProfilePhoto(UUID adminId, org.springframework.web.multipart.MultipartFile file, HttpServletRequest httpRequest) {',
  '        validateImageFile(file);',
  '        Admin admin = adminRepository.findById(adminId)',
  '                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(',
  '                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));',
  '',
  '        String photoUrl = googleDriveService.uploadFile(file);',
  '        admin.setProfilePhoto(photoUrl);',
  '        Admin savedAdmin = adminRepository.save(admin);',
  '',
  '        String ipAddress = extractClientIp(httpRequest);',
  '        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null',
  '                ? httpRequest.getHeader("User-Agent") : "Unknown Device";',
  '',
  '        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_UPDATED from IP: " + ipAddress + " Device: " + device);',
  '',
  '        return AdminProfileResponse.builder()',
  '                .success(true)',
  '                .message("Profile photo updated successfully")',
  '                .timestamp(LocalDateTime.now().toString())',
  '                .data(AdminProfileResponse.DataInfo.builder()',
  '                        .admin(mapToAdminInfo(savedAdmin))',
  '                        .ipAddress(ipAddress)',
  '                        .device(device)',
  '                        .build())',
  '                .build();',
  '    }',
  '',
  '    public AdminProfileResponse removeProfilePhoto(UUID adminId, HttpServletRequest httpRequest) {',
  '        Admin admin = adminRepository.findById(adminId)',
  '                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(',
  '                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));',
  '',
  '        admin.setProfilePhoto(null);',
  '        Admin savedAdmin = adminRepository.save(admin);',
  '',
  '        String ipAddress = extractClientIp(httpRequest);',
  '        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null',
  '                ? httpRequest.getHeader("User-Agent") : "Unknown Device";',
  '',
  '        auditService.logAction(adminId, "ADMIN_PROFILE_PHOTO_REMOVED from IP: " + ipAddress);',
  '',
  '        return AdminProfileResponse.builder()',
  '                .success(true)',
  '                .message("Profile photo removed successfully")',
  '                .timestamp(LocalDateTime.now().toString())',
  '                .data(AdminProfileResponse.DataInfo.builder()',
  '                        .admin(mapToAdminInfo(savedAdmin))',
  '                        .ipAddress(ipAddress)',
  '                        .device(device)',
  '                        .build())',
  '                .build();',
  '    }',
  '',
  '    public AdminProfileResponse uploadCoverPhoto(UUID adminId, org.springframework.web.multipart.MultipartFile file, HttpServletRequest httpRequest) {',
  '        validateImageFile(file);',
  '        Admin admin = adminRepository.findById(adminId)',
  '                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(',
  '                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));',
  '',
  '        String coverUrl = googleDriveService.uploadFile(file);',
  '        admin.setCoverPhoto(coverUrl);',
  '        Admin savedAdmin = adminRepository.save(admin);',
  '',
  '        String ipAddress = extractClientIp(httpRequest);',
  '        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null',
  '                ? httpRequest.getHeader("User-Agent") : "Unknown Device";',
  '',
  '        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_UPDATED from IP: " + ipAddress + " Device: " + device);',
  '',
  '        return AdminProfileResponse.builder()',
  '                .success(true)',
  '                .message("Cover photo updated successfully")',
  '                .timestamp(LocalDateTime.now().toString())',
  '                .data(AdminProfileResponse.DataInfo.builder()',
  '                        .admin(mapToAdminInfo(savedAdmin))',
  '                        .ipAddress(ipAddress)',
  '                        .device(device)',
  '                        .build())',
  '                .build();',
  '    }',
  '',
  '    public AdminProfileResponse removeCoverPhoto(UUID adminId, HttpServletRequest httpRequest) {',
  '        Admin admin = adminRepository.findById(adminId)',
  '                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(',
  '                        HttpStatus.NOT_FOUND, "Admin not found with ID: " + adminId));',
  '',
  '        admin.setCoverPhoto(null);',
  '        Admin savedAdmin = adminRepository.save(admin);',
  '',
  '        String ipAddress = extractClientIp(httpRequest);',
  '        String device = httpRequest != null && httpRequest.getHeader("User-Agent") != null',
  '                ? httpRequest.getHeader("User-Agent") : "Unknown Device";',
  '',
  '        auditService.logAction(adminId, "ADMIN_COVER_PHOTO_REMOVED from IP: " + ipAddress);',
  '',
  '        return AdminProfileResponse.builder()',
  '                .success(true)',
  '                .message("Cover photo removed successfully")',
  '                .timestamp(LocalDateTime.now().toString())',
  '                .data(AdminProfileResponse.DataInfo.builder()',
  '                        .admin(mapToAdminInfo(savedAdmin))',
  '                        .ipAddress(ipAddress)',
  '                        .device(device)',
  '                        .build())',
  '                .build();',
  '    }',
  '',
  '    private void validateImageFile(org.springframework.web.multipart.MultipartFile file) {',
  '        if (file == null || file.isEmpty()) {',
  '            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");',
  '        }',
  '        if (file.getSize() > 5 * 1024 * 1024) {',
  '            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "File size exceeds 5MB limit");',
  '        }',
  '        String contentType = file.getContentType();',
  '        if (contentType == null || !(contentType.equalsIgnoreCase("image/jpeg") || contentType.equalsIgnoreCase("image/png") || contentType.equalsIgnoreCase("image/webp"))) {',
  '            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid file type. Only JPEG, PNG, and WebP are allowed");',
  '        }',
  '        try {',
  '            byte[] bytes = file.getBytes();',
  '            if (bytes.length < 4) {',
  '                throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Corrupted image file");',
  '            }',
  '            boolean isJpeg = (bytes[0] == (byte)0xFF && bytes[1] == (byte)0xD8);',
  '            boolean isPng = (bytes[0] == (byte)0x89 && bytes[1] == (byte)0x50 && bytes[2] == (byte)0x4E && bytes[3] == (byte)0x47);',
  '            boolean isWebp = bytes.length > 12 && (bytes[0] == (byte)\'R\' && bytes[1] == (byte)\'I\' && bytes[2] == (byte)\'F\' && bytes[3] == (byte)\'F\' && bytes[8] == (byte)\'W\' && bytes[9] == (byte)\'E\' && bytes[10] == (byte)\'B\' && bytes[11] == (byte)\'P\');',
  '            if (!isJpeg && !isPng && !isWebp) {',
  '                throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid image signature. Content does not match MIME type");',
  '            }',
  '        } catch (java.io.IOException e) {',
  '            throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot read file bytes");',
  '        }',
  '    }',
  '',
  '    private String sanitizeInput(String input) {'
].join('\r\n');
content = content.replace(targetSanitize, methodsToAdd);

fs.writeFileSync(path, content, 'utf8');
console.log('Successfully updated AdminAuthService.java');

