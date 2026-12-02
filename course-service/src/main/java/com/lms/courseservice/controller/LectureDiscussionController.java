package com.lms.courseservice.controller;

import com.lms.courseservice.dto.*;
import com.lms.courseservice.service.LectureDiscussionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/courses")
@RequiredArgsConstructor
@Slf4j
public class LectureDiscussionController {

    private final LectureDiscussionService discussionService;

    /**
     * Get discussions for a course. Publicly readable or accessible to enrolled users.
     */
    @GetMapping("/{courseId}/discussions")
    public ResponseEntity<ApiResponse<List<DiscussionResponseDto>>> getDiscussions(
            @PathVariable Long courseId,
            @RequestParam(required = false) Long lectureId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean isResolved) {
        
        UUID currentUserId = extractUserId();
        String uidStr = currentUserId != null ? currentUserId.toString() : null;

        List<DiscussionResponseDto> discussions = discussionService.getDiscussions(
                courseId, lectureId, type, isResolved, uidStr);

        return ResponseEntity.ok(ApiResponse.<List<DiscussionResponseDto>>builder()
                .success(true)
                .message("Discussions retrieved successfully")
                .data(discussions)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Create a new classroom discussion.
     */
    @PostMapping("/{courseId}/discussions")
    public ResponseEntity<ApiResponse<DiscussionResponseDto>> createDiscussion(
            @PathVariable Long courseId,
            @Valid @RequestBody CreateDiscussionRequest request) {
        
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionResponseDto created = discussionService.createDiscussion(
                courseId, request, userId, role, null);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<DiscussionResponseDto>builder()
                .success(true)
                .message("Discussion created successfully")
                .data(created)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Get a single discussion by ID.
     */
    @GetMapping("/discussions/{id}")
    public ResponseEntity<ApiResponse<DiscussionResponseDto>> getDiscussionById(@PathVariable Long id) {
        UUID currentUserId = extractUserId();
        String uidStr = currentUserId != null ? currentUserId.toString() : null;

        DiscussionResponseDto discussion = discussionService.getDiscussionById(id, uidStr);

        return ResponseEntity.ok(ApiResponse.<DiscussionResponseDto>builder()
                .success(true)
                .message("Discussion retrieved successfully")
                .data(discussion)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Update an existing discussion.
     */
    @PutMapping("/discussions/{id}")
    public ResponseEntity<ApiResponse<DiscussionResponseDto>> updateDiscussion(
            @PathVariable Long id,
            @Valid @RequestBody UpdateDiscussionRequest request) {
        
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionResponseDto updated = discussionService.updateDiscussion(id, request, userId, role);

        return ResponseEntity.ok(ApiResponse.<DiscussionResponseDto>builder()
                .success(true)
                .message("Discussion updated successfully")
                .data(updated)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Soft delete a discussion.
     */
    @DeleteMapping("/discussions/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDiscussion(@PathVariable Long id) {
        UUID userId = requireUserId();
        String role = extractRole();

        discussionService.deleteDiscussion(id, userId, role);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Discussion deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Add a reply to a discussion.
     */
    @PostMapping("/discussions/{id}/replies")
    public ResponseEntity<ApiResponse<DiscussionReplyDto>> createReply(
            @PathVariable Long id,
            @Valid @RequestBody CreateReplyRequest request) {
        
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionReplyDto reply = discussionService.createReply(id, request, userId, role, null);

        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<DiscussionReplyDto>builder()
                .success(true)
                .message("Reply created successfully")
                .data(reply)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Update a reply.
     */
    @PutMapping("/discussions/replies/{id}")
    public ResponseEntity<ApiResponse<DiscussionReplyDto>> updateReply(
            @PathVariable Long id,
            @Valid @RequestBody UpdateReplyRequest request) {
        
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionReplyDto updated = discussionService.updateReply(id, request, userId, role);

        return ResponseEntity.ok(ApiResponse.<DiscussionReplyDto>builder()
                .success(true)
                .message("Reply updated successfully")
                .data(updated)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Soft delete a reply.
     */
    @DeleteMapping("/discussions/replies/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteReply(@PathVariable Long id) {
        UUID userId = requireUserId();
        String role = extractRole();

        discussionService.deleteReply(id, userId, role);

        return ResponseEntity.ok(ApiResponse.<Void>builder()
                .success(true)
                .message("Reply deleted successfully")
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Upvote/un-upvote a discussion.
     */
    @PostMapping("/discussions/{id}/upvote")
    public ResponseEntity<ApiResponse<UpvoteToggleResponse>> toggleDiscussionUpvote(@PathVariable Long id) {
        UUID userId = requireUserId();
        UpvoteToggleResponse response = discussionService.toggleDiscussionUpvote(id, userId);

        return ResponseEntity.ok(ApiResponse.<UpvoteToggleResponse>builder()
                .success(true)
                .message(response.getUpvoted() ? "Discussion upvoted" : "Discussion upvote removed")
                .data(response)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Upvote/un-upvote a reply.
     */
    @PostMapping("/discussions/replies/{id}/upvote")
    public ResponseEntity<ApiResponse<UpvoteToggleResponse>> toggleReplyUpvote(@PathVariable Long id) {
        UUID userId = requireUserId();
        UpvoteToggleResponse response = discussionService.toggleReplyUpvote(id, userId);

        return ResponseEntity.ok(ApiResponse.<UpvoteToggleResponse>builder()
                .success(true)
                .message(response.getUpvoted() ? "Reply upvoted" : "Reply upvote removed")
                .data(response)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Pin/un-pin discussion (Instructor or Admin).
     */
    @PatchMapping("/discussions/{id}/pin")
    public ResponseEntity<ApiResponse<DiscussionResponseDto>> togglePin(@PathVariable Long id) {
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionResponseDto response = discussionService.togglePin(id, userId, role);

        return ResponseEntity.ok(ApiResponse.<DiscussionResponseDto>builder()
                .success(true)
                .message(Boolean.TRUE.equals(response.getIsPinned()) ? "Discussion pinned" : "Discussion unpinned")
                .data(response)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    /**
     * Resolve/un-resolve discussion (Author, Instructor, or Admin).
     */
    @PatchMapping("/discussions/{id}/resolve")
    public ResponseEntity<ApiResponse<DiscussionResponseDto>> toggleResolve(@PathVariable Long id) {
        UUID userId = requireUserId();
        String role = extractRole();

        DiscussionResponseDto response = discussionService.toggleResolve(id, userId, role);

        return ResponseEntity.ok(ApiResponse.<DiscussionResponseDto>builder()
                .success(true)
                .message(Boolean.TRUE.equals(response.getIsResolved()) ? "Discussion marked resolved" : "Discussion reopened")
                .data(response)
                .timestamp(LocalDateTime.now().toString())
                .build());
    }

    // ============================================================
    // AUTHENTICATION UTILITIES
    // ============================================================

    private UUID requireUserId() {
        UUID userId = extractUserId();
        if (userId == null) {
            throw new AccessDeniedException("Authentication required for this operation");
        }
        return userId;
    }

    private UUID extractUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof UUID) {
            return (UUID) principal;
        }
        try {
            return UUID.fromString(principal.toString());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String extractRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return "STUDENT";
        }
        return auth.getAuthorities().stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .map(r -> r.replace("ROLE_", ""))
                .orElse("STUDENT");
    }
}

