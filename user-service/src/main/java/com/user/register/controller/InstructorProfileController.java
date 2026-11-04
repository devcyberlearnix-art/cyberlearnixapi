package com.user.register.controller;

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
        UserProfileResponse profile = userService.getLoggedInUserProfile(request);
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
