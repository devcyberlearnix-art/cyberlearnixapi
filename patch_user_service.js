const fs = require('fs');

// 1. UpdateUserProfileRequest.java
const reqPath = 'user-service/src/main/java/com/user/register/dto/UpdateUserProfileRequest.java';
let reqContent = fs.readFileSync(reqPath, 'utf8').replace(/\r\n/g, '\n');

if (!reqContent.includes('private String coverPhoto;')) {
    reqContent = reqContent.replace(
        'private String profilePhoto;',
        'private String profilePhoto;\n\n    private String coverPhoto;'
    );
    reqContent = reqContent.replace(
        '&& profilePhoto == null',
        '&& profilePhoto == null && coverPhoto == null'
    );
    fs.writeFileSync(reqPath, reqContent, 'utf8');
    console.log('Updated UpdateUserProfileRequest.java');
}

// 2. UserService.java
const userServicePath = 'user-service/src/main/java/com/user/register/service/UserService.java';
let userServiceContent = fs.readFileSync(userServicePath, 'utf8').replace(/\r\n/g, '\n');

if (!userServiceContent.includes('if (updateRequest.getCoverPhoto() != null) user.setCoverPhoto(updateRequest.getCoverPhoto());')) {
    userServiceContent = userServiceContent.replace(
        'if (updateRequest.getProfilePhoto() != null) user.setProfilePhoto(updateRequest.getProfilePhoto());',
        'if (updateRequest.getProfilePhoto() != null) user.setProfilePhoto(updateRequest.getProfilePhoto());\n        if (updateRequest.getCoverPhoto() != null) user.setCoverPhoto(updateRequest.getCoverPhoto());'
    );
    fs.writeFileSync(userServicePath, userServiceContent, 'utf8');
    console.log('Updated UserService.java');
}

// 3. ServiceAuthFilter.java
const filterPath = 'user-service/src/main/java/com/user/register/security/ServiceAuthFilter.java';
let filterContent = fs.readFileSync(filterPath, 'utf8').replace(/\r\n/g, '\n');

const oldFilterBlock = `        // Check if this is an internal endpoint
        String path = request.getRequestURI();
        if (isInternalEndpoint(path, request.getMethod())) {
            String authHeader = request.getHeader(serviceAuthUtil.getAuthHeaderName());

            if (authHeader == null || authHeader.isEmpty()) {
                log.warn("Missing service auth header for internal endpoint: {}", path);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing service authentication");
                return;
            }

            if (!serviceAuthUtil.validateServiceToken(authHeader)) {
                log.warn("Invalid service token for internal endpoint: {}", path);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid service authentication");
                return;
            }
        }`;

const newFilterBlock = `        // Check if this is an internal endpoint
        String path = request.getRequestURI();
        if (isInternalEndpoint(path, request.getMethod())) {
            String authHeader = request.getHeader(serviceAuthUtil.getAuthHeaderName());
            String userBearer = request.getHeader("Authorization");

            // Allow authenticated user tokens (e.g. instructors, admins, students) through to the security filter chain
            if (userBearer != null && userBearer.startsWith("Bearer ") && (authHeader == null || authHeader.isEmpty())) {
                filterChain.doFilter(request, response);
                return;
            }

            if (authHeader == null || authHeader.isEmpty()) {
                log.warn("Missing service auth header for internal endpoint: {}", path);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing service authentication");
                return;
            }

            if (!serviceAuthUtil.validateServiceToken(authHeader)) {
                log.warn("Invalid service token for internal endpoint: {}", path);
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid service authentication");
                return;
            }
        }`;

if (!filterContent.includes('userBearer.startsWith("Bearer ")')) {
    filterContent = filterContent.replace(oldFilterBlock, newFilterBlock);
    fs.writeFileSync(filterPath, filterContent, 'utf8');
    console.log('Updated ServiceAuthFilter.java');
}

// 4. UserController.java - support both POST & PUT and fallback param names for photo and cover-photo
const userCtrlPath = 'user-service/src/main/java/com/user/register/controller/UserController.java';
let userCtrlContent = fs.readFileSync(userCtrlPath, 'utf8').replace(/\r\n/g, '\n');

const oldPhotoMapping = `    @PutMapping("/me/photo")
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadProfilePhoto(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            UserProfileResponse updatedProfile = userService.uploadProfilePhoto(request, file);`;

const newPhotoMapping = `    @RequestMapping(value = "/me/photo", method = {RequestMethod.POST, RequestMethod.PUT}, consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadProfilePhoto(
            HttpServletRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "photo", required = false) MultipartFile photo
    ) {
        MultipartFile uploadFile = file != null ? file : photo;
        if (uploadFile == null || uploadFile.isEmpty()) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, "File is required and cannot be empty", null, LocalDateTime.now()));
        }
        try {
            UserProfileResponse updatedProfile = userService.uploadProfilePhoto(request, uploadFile);`;

const oldCoverMapping = `    @PutMapping("/me/cover-photo")
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadCoverPhoto(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            UserProfileResponse updatedProfile = userService.uploadCoverPhoto(request, file);`;

const newCoverMapping = `    @RequestMapping(value = "/me/cover-photo", method = {RequestMethod.POST, RequestMethod.PUT}, consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadCoverPhoto(
            HttpServletRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "coverPhoto", required = false) MultipartFile coverPhoto
    ) {
        MultipartFile uploadFile = file != null ? file : coverPhoto;
        if (uploadFile == null || uploadFile.isEmpty()) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, "File is required and cannot be empty", null, LocalDateTime.now()));
        }
        try {
            UserProfileResponse updatedProfile = userService.uploadCoverPhoto(request, uploadFile);`;

if (!userCtrlContent.includes('RequestMethod.POST, RequestMethod.PUT')) {
    userCtrlContent = userCtrlContent.replace(oldPhotoMapping, newPhotoMapping);
    userCtrlContent = userCtrlContent.replace(oldCoverMapping, newCoverMapping);
    fs.writeFileSync(userCtrlPath, userCtrlContent, 'utf8');
    console.log('Updated UserController.java');
}

// 5. InstructorProfileController.java
const instProfilePath = 'user-service/src/main/java/com/user/register/controller/InstructorProfileController.java';
const newInstProfileContent = `package com.user.register.controller;

import com.user.register.dto.ApiResponse;
import com.user.register.dto.InstructorProfileDTO;
import com.user.register.dto.UpdateUserProfileRequest;
import com.user.register.dto.UserProfileResponse;
import com.user.register.service.InstructorProfileService;
import com.user.register.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/instructors")
@RequiredArgsConstructor
public class InstructorProfileController {

    private final InstructorProfileService instructorProfileService;
    private final UserService userService;

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMyInstructorProfile(HttpServletRequest request) {
        UserProfileResponse profile = userService.getUserProfile(request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Instructor profile fetched successfully", profile, LocalDateTime.now())
        );
    }

    @RequestMapping(value = {"/profile", "/me"}, method = {RequestMethod.PUT, RequestMethod.PATCH})
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateInstructorProfile(
            HttpServletRequest request,
            @Valid @RequestBody UpdateUserProfileRequest updateRequest) {
        UserProfileResponse updatedProfile = userService.updateUserProfile(request, updateRequest);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Instructor profile updated successfully", updatedProfile, LocalDateTime.now())
        );
    }

    @RequestMapping(value = {"/profile/photo", "/me/photo"}, method = {RequestMethod.POST, RequestMethod.PUT}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadInstructorPhoto(
            HttpServletRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "photo", required = false) MultipartFile photo) {
        MultipartFile uploadFile = file != null ? file : photo;
        if (uploadFile == null || uploadFile.isEmpty()) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, "File is required and cannot be empty", null, LocalDateTime.now()));
        }
        UserProfileResponse updatedProfile = userService.uploadProfilePhoto(request, uploadFile);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile photo updated successfully", updatedProfile, LocalDateTime.now())
        );
    }

    @DeleteMapping({"/profile/photo", "/me/photo"})
    public ResponseEntity<ApiResponse<UserProfileResponse>> deleteInstructorPhoto(HttpServletRequest request) {
        UserProfileResponse updatedProfile = userService.removeProfilePhoto(request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile photo removed successfully", updatedProfile, LocalDateTime.now())
        );
    }

    @RequestMapping(value = {"/profile/cover-photo", "/me/cover-photo"}, method = {RequestMethod.POST, RequestMethod.PUT}, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UserProfileResponse>> uploadInstructorCoverPhoto(
            HttpServletRequest request,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "coverPhoto", required = false) MultipartFile coverPhoto) {
        MultipartFile uploadFile = file != null ? file : coverPhoto;
        if (uploadFile == null || uploadFile.isEmpty()) {
            return ResponseEntity.status(400)
                    .body(new ApiResponse<>(false, "File is required and cannot be empty", null, LocalDateTime.now()));
        }
        UserProfileResponse updatedProfile = userService.uploadCoverPhoto(request, uploadFile);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Cover photo updated successfully", updatedProfile, LocalDateTime.now())
        );
    }

    @DeleteMapping({"/profile/cover-photo", "/me/cover-photo"})
    public ResponseEntity<ApiResponse<UserProfileResponse>> deleteInstructorCoverPhoto(HttpServletRequest request) {
        UserProfileResponse updatedProfile = userService.removeCoverPhoto(request);
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Cover photo removed successfully", updatedProfile, LocalDateTime.now())
        );
    }

    @GetMapping("/{instructorId}/profile")
    public ResponseEntity<ApiResponse<InstructorProfileDTO>> getInstructorProfile(
            @PathVariable UUID instructorId) {
        try {
            InstructorProfileDTO profile = instructorProfileService.getInstructorProfile(instructorId);
            return ResponseEntity.ok(
                    new ApiResponse<>(true, "Instructor profile fetched successfully", profile, LocalDateTime.now())
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(404)
                    .body(new ApiResponse<>(false, e.getMessage(), null, LocalDateTime.now()));
        }
    }
}
`;

fs.writeFileSync(instProfilePath, newInstProfileContent, 'utf8');
console.log('Updated InstructorProfileController.java');

