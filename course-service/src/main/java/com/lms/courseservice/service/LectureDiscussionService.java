package com.lms.courseservice.service;

import com.lms.courseservice.dto.*;
import com.lms.courseservice.entity.*;
import com.lms.courseservice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LectureDiscussionService {

    private final LectureDiscussionRepository discussionRepository;
    private final DiscussionReplyRepository replyRepository;
    private final DiscussionUpvoteRepository upvoteRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    /**
     * Get discussions for a course, optionally filtered by lectureId, type, or solved status.
     */
    @Transactional(readOnly = true)
    public List<DiscussionResponseDto> getDiscussions(
            Long courseId, Long lectureId, String type, Boolean isResolved, String currentUserId) {
        
        List<LectureDiscussion> discussions;
        if (lectureId != null) {
            discussions = discussionRepository.findByCourseIdAndLectureIdAndIsDeletedFalseOrderByIsPinnedDescCreatedAtDesc(courseId, lectureId);
        } else {
            discussions = discussionRepository.findByCourseIdAndIsDeletedFalseOrderByIsPinnedDescCreatedAtDesc(courseId);
        }

        if (type != null && !type.isBlank()) {
            discussions = discussions.stream()
                    .filter(d -> type.equalsIgnoreCase(d.getType()))
                    .collect(Collectors.toList());
        }

        if (isResolved != null) {
            discussions = discussions.stream()
                    .filter(d -> isResolved.equals(d.getIsResolved()))
                    .collect(Collectors.toList());
        }

        return discussions.stream()
                .map(d -> mapToDto(d, currentUserId))
                .collect(Collectors.toList());
    }

    /**
     * Get a single discussion by ID.
     */
    @Transactional(readOnly = true)
    public DiscussionResponseDto getDiscussionById(Long id, String currentUserId) {
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + id));
        return mapToDto(discussion, currentUserId);
    }

    /**
     * Create a new classroom discussion.
     */
    @Transactional
    public DiscussionResponseDto createDiscussion(
            Long courseId, CreateDiscussionRequest request, UUID userId, String userRole, String resolvedName) {
        
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + courseId));

        validateParticipationAccess(course, userId, userRole);

        String authorName = (request.getUserName() != null && !request.getUserName().isBlank())
                ? request.getUserName()
                : (resolvedName != null ? resolvedName : "Practitioner");

        LectureDiscussion discussion = LectureDiscussion.builder()
                .courseId(courseId)
                .sectionId(request.getSectionId())
                .lectureId(request.getLectureId())
                .userId(userId.toString())
                .userName(authorName)
                .userAvatar(request.getUserAvatar())
                .userRole(userRole != null ? userRole : "STUDENT")
                .title(request.getTitle())
                .content(request.getContent())
                .type(request.getType() != null && !request.getType().isBlank() ? request.getType() : "qa")
                .isPinned(false)
                .isResolved(false)
                .isEdited(false)
                .isDeleted(false)
                .upvotes(0)
                .build();

        LectureDiscussion saved = discussionRepository.save(discussion);
        log.info("Created classroom discussion id={} for courseId={} by userId={}", saved.getId(), courseId, userId);
        DiscussionResponseDto dto = mapToDto(saved, userId.toString());
        broadcastDiscussionEvent(courseId, saved.getLectureId(), "NEW_DISCUSSION", dto);
        return dto;
    }

    /**
     * Update an existing discussion.
     */
    @Transactional
    public DiscussionResponseDto updateDiscussion(
            Long discussionId, UpdateDiscussionRequest request, UUID userId, String userRole) {
        
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        boolean isAuthor = discussion.getUserId().equals(userId.toString());
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isAuthor && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to update this discussion");
        }

        if (request.getTitle() != null) {
            discussion.setTitle(request.getTitle());
        }
        discussion.setContent(request.getContent());
        discussion.setIsEdited(true);

        LectureDiscussion updated = discussionRepository.save(discussion);
        log.info("Updated discussion id={} by userId={}", discussionId, userId);
        DiscussionResponseDto dto = mapToDto(updated, userId.toString());
        broadcastDiscussionEvent(updated.getCourseId(), updated.getLectureId(), "UPDATE_DISCUSSION", dto);
        return dto;
    }

    /**
     * Soft-delete a discussion.
     */
    @Transactional
    public void deleteDiscussion(Long discussionId, UUID userId, String userRole) {
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        Course course = courseRepository.findById(discussion.getCourseId()).orElse(null);
        boolean isAuthor = discussion.getUserId().equals(userId.toString());
        boolean isCourseInstructor = course != null && course.getInstructorId() != null && course.getInstructorId().equals(userId);
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isAuthor && !isCourseInstructor && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to delete this discussion");
        }

        discussion.setIsDeleted(true);
        discussionRepository.save(discussion);
        log.info("Soft-deleted discussion id={} by userId={}", discussionId, userId);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("discussionId", discussionId);
        broadcastDiscussionEvent(discussion.getCourseId(), discussion.getLectureId(), "DELETE_DISCUSSION", payload);
    }

    /**
     * Add a reply to a discussion.
     */
    @Transactional
    public DiscussionReplyDto createReply(
            Long discussionId, CreateReplyRequest request, UUID userId, String userRole, String resolvedName) {
        
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        Course course = courseRepository.findById(discussion.getCourseId())
                .orElseThrow(() -> new RuntimeException("Course not found with ID: " + discussion.getCourseId()));

        validateParticipationAccess(course, userId, userRole);

        boolean isInstructorOrAdmin = isStaffOrAdmin(userRole) ||
                (course.getInstructorId() != null && course.getInstructorId().equals(userId));

        String authorName = (request.getUserName() != null && !request.getUserName().isBlank())
                ? request.getUserName()
                : (resolvedName != null ? resolvedName : "Practitioner");

        DiscussionReply reply = DiscussionReply.builder()
                .discussion(discussion)
                .userId(userId.toString())
                .userName(authorName)
                .userAvatar(request.getUserAvatar())
                .userRole(userRole != null ? userRole : "STUDENT")
                .content(request.getContent())
                .isInstructorAnswer(isInstructorOrAdmin)
                .isEdited(false)
                .isDeleted(false)
                .upvotes(0)
                .build();

        DiscussionReply saved = replyRepository.save(reply);
        log.info("Created reply id={} for discussion id={} by userId={}", saved.getId(), discussionId, userId);
        DiscussionReplyDto replyDto = mapReplyToDto(saved, userId.toString());
        broadcastDiscussionEvent(discussion.getCourseId(), discussion.getLectureId(), "NEW_REPLY", replyDto);
        return replyDto;
    }

    /**
     * Update an existing reply.
     */
    @Transactional
    public DiscussionReplyDto updateReply(
            Long replyId, UpdateReplyRequest request, UUID userId, String userRole) {
        
        DiscussionReply reply = replyRepository.findByIdAndIsDeletedFalse(replyId)
                .orElseThrow(() -> new RuntimeException("Reply not found with ID: " + replyId));

        boolean isAuthor = reply.getUserId().equals(userId.toString());
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isAuthor && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to update this reply");
        }

        reply.setContent(request.getContent());
        reply.setIsEdited(true);

        DiscussionReply updated = replyRepository.save(reply);
        log.info("Updated reply id={} by userId={}", replyId, userId);
        DiscussionReplyDto replyDto = mapReplyToDto(updated, userId.toString());
        LectureDiscussion parent = updated.getDiscussion();
        if (parent != null) {
            broadcastDiscussionEvent(parent.getCourseId(), parent.getLectureId(), "UPDATE_REPLY", replyDto);
        }
        return replyDto;
    }

    /**
     * Soft-delete a reply.
     */
    @Transactional
    public void deleteReply(Long replyId, UUID userId, String userRole) {
        DiscussionReply reply = replyRepository.findByIdAndIsDeletedFalse(replyId)
                .orElseThrow(() -> new RuntimeException("Reply not found with ID: " + replyId));

        LectureDiscussion discussion = reply.getDiscussion();
        Course course = discussion != null ? courseRepository.findById(discussion.getCourseId()).orElse(null) : null;

        boolean isAuthor = reply.getUserId().equals(userId.toString());
        boolean isCourseInstructor = course != null && course.getInstructorId() != null && course.getInstructorId().equals(userId);
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isAuthor && !isCourseInstructor && !isAdmin) {
            throw new AccessDeniedException("You are not authorized to delete this reply");
        }

        reply.setIsDeleted(true);
        replyRepository.save(reply);
        log.info("Soft-deleted reply id={} by userId={}", replyId, userId);
        if (discussion != null) {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("discussionId", discussion.getId());
            payload.put("replyId", replyId);
            broadcastDiscussionEvent(discussion.getCourseId(), discussion.getLectureId(), "DELETE_REPLY", payload);
        }
    }

    /**
     * Toggle upvote on a discussion.
     */
    @Transactional
    public UpvoteToggleResponse toggleDiscussionUpvote(Long discussionId, UUID userId) {
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        String uidStr = userId.toString();
        boolean alreadyUpvoted = upvoteRepository.existsByUserIdAndTargetTypeAndTargetId(
                uidStr, "DISCUSSION", discussionId);

        boolean nowUpvoted;
        if (alreadyUpvoted) {
            upvoteRepository.deleteByUserIdAndTargetTypeAndTargetId(uidStr, "DISCUSSION", discussionId);
            discussion.setUpvotes(Math.max(0, discussion.getUpvotes() - 1));
            nowUpvoted = false;
        } else {
            DiscussionUpvote upvote = DiscussionUpvote.builder()
                    .userId(uidStr)
                    .targetType("DISCUSSION")
                    .targetId(discussionId)
                    .build();
            upvoteRepository.save(upvote);
            discussion.setUpvotes(discussion.getUpvotes() + 1);
            nowUpvoted = true;
        }

        discussionRepository.save(discussion);
        log.info("Toggled upvote for discussion id={} by userId={}, nowUpvoted={}, count={}",
                discussionId, userId, nowUpvoted, discussion.getUpvotes());

        UpvoteToggleResponse response = UpvoteToggleResponse.builder()
                .upvoted(nowUpvoted)
                .upvotesCount(discussion.getUpvotes())
                .targetType("DISCUSSION")
                .targetId(discussionId)
                .build();
        broadcastDiscussionEvent(discussion.getCourseId(), discussion.getLectureId(), "UPVOTE_TOGGLED", response);
        return response;
    }

    /**
     * Toggle upvote on a reply.
     */
    @Transactional
    public UpvoteToggleResponse toggleReplyUpvote(Long replyId, UUID userId) {
        DiscussionReply reply = replyRepository.findByIdAndIsDeletedFalse(replyId)
                .orElseThrow(() -> new RuntimeException("Reply not found with ID: " + replyId));

        String uidStr = userId.toString();
        boolean alreadyUpvoted = upvoteRepository.existsByUserIdAndTargetTypeAndTargetId(
                uidStr, "REPLY", replyId);

        boolean nowUpvoted;
        if (alreadyUpvoted) {
            upvoteRepository.deleteByUserIdAndTargetTypeAndTargetId(uidStr, "REPLY", replyId);
            reply.setUpvotes(Math.max(0, reply.getUpvotes() - 1));
            nowUpvoted = false;
        } else {
            DiscussionUpvote upvote = DiscussionUpvote.builder()
                    .userId(uidStr)
                    .targetType("REPLY")
                    .targetId(replyId)
                    .build();
            upvoteRepository.save(upvote);
            reply.setUpvotes(reply.getUpvotes() + 1);
            nowUpvoted = true;
        }

        replyRepository.save(reply);
        log.info("Toggled upvote for reply id={} by userId={}, nowUpvoted={}, count={}",
                replyId, userId, nowUpvoted, reply.getUpvotes());

        UpvoteToggleResponse response = UpvoteToggleResponse.builder()
                .upvoted(nowUpvoted)
                .upvotesCount(reply.getUpvotes())
                .targetType("REPLY")
                .targetId(replyId)
                .build();
        LectureDiscussion parent = reply.getDiscussion();
        if (parent != null) {
            broadcastDiscussionEvent(parent.getCourseId(), parent.getLectureId(), "UPVOTE_TOGGLED", response);
        }
        return response;
    }

    /**
     * Toggle pinned status of a discussion (Instructor or Admin).
     */
    @Transactional
    public DiscussionResponseDto togglePin(Long discussionId, UUID userId, String userRole) {
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        Course course = courseRepository.findById(discussion.getCourseId()).orElse(null);
        boolean isCourseInstructor = course != null && course.getInstructorId() != null && course.getInstructorId().equals(userId);
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isCourseInstructor && !isAdmin) {
            throw new AccessDeniedException("Only course instructor or admin can pin discussions");
        }

        discussion.setIsPinned(!Boolean.TRUE.equals(discussion.getIsPinned()));
        LectureDiscussion saved = discussionRepository.save(discussion);
        log.info("Toggled pinned status for discussion id={} to {}", discussionId, saved.getIsPinned());
        DiscussionResponseDto dto = mapToDto(saved, userId.toString());
        broadcastDiscussionEvent(saved.getCourseId(), saved.getLectureId(), "PIN_TOGGLED", dto);
        return dto;
    }

    /**
     * Toggle resolved status of a discussion (Author, Instructor or Admin).
     */
    @Transactional
    public DiscussionResponseDto toggleResolve(Long discussionId, UUID userId, String userRole) {
        LectureDiscussion discussion = discussionRepository.findByIdAndIsDeletedFalse(discussionId)
                .orElseThrow(() -> new RuntimeException("Discussion not found with ID: " + discussionId));

        Course course = courseRepository.findById(discussion.getCourseId()).orElse(null);
        boolean isAuthor = discussion.getUserId().equals(userId.toString());
        boolean isCourseInstructor = course != null && course.getInstructorId() != null && course.getInstructorId().equals(userId);
        boolean isAdmin = isStaffOrAdmin(userRole);

        if (!isAuthor && !isCourseInstructor && !isAdmin) {
            throw new AccessDeniedException("Only the author, instructor, or admin can resolve this discussion");
        }

        discussion.setIsResolved(!Boolean.TRUE.equals(discussion.getIsResolved()));
        LectureDiscussion saved = discussionRepository.save(discussion);
        log.info("Toggled resolved status for discussion id={} to {}", discussionId, saved.getIsResolved());
        DiscussionResponseDto dto = mapToDto(saved, userId.toString());
        broadcastDiscussionEvent(saved.getCourseId(), saved.getLectureId(), "RESOLVE_TOGGLED", dto);
        return dto;
    }

    // ============================================================
    // HELPER METHODS
    // ============================================================

    private void broadcastDiscussionEvent(Long courseId, Long lectureId, String type, Object data) {
        if (messagingTemplate == null || courseId == null) {
            return;
        }
        Map<String, Object> event = new LinkedHashMap<>();
        event.put("type", type);
        event.put("courseId", courseId);
        event.put("lectureId", lectureId);
        event.put("timestamp", System.currentTimeMillis());
        event.put("data", data);

        try {
            if (lectureId != null) {
                String lectureTopic = "/topic/courses." + courseId + ".lectures." + lectureId;
                messagingTemplate.convertAndSend(lectureTopic, event);
                log.info("Broadcasted STOMP event '{}' to {}", type, lectureTopic);
            }
            String courseTopic = "/topic/courses." + courseId;
            messagingTemplate.convertAndSend(courseTopic, event);
            log.info("Broadcasted STOMP event '{}' to {}", type, courseTopic);
        } catch (Exception ex) {
            log.warn("Non-fatal: Failed to broadcast STOMP discussion event: {}", ex.getMessage());
        }
    }
    // ============================================================

    private void validateParticipationAccess(Course course, UUID userId, String userRole) {
        if (isStaffOrAdmin(userRole)) {
            return;
        }
        if (course.getInstructorId() != null && course.getInstructorId().equals(userId)) {
            return;
        }
        boolean isEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(userId, course.getId());
        if (!isEnrolled) {
            throw new AccessDeniedException("Enrollment or instructor privilege required to participate in classroom discussions");
        }
    }

    private boolean isStaffOrAdmin(String userRole) {
        if (userRole == null) return false;
        String r = userRole.toUpperCase();
        return r.contains("ADMIN") || r.contains("INSTRUCTOR");
    }

    private DiscussionResponseDto mapToDto(LectureDiscussion d, String currentUserId) {
        List<DiscussionReplyDto> replyDtos = Collections.emptyList();
        if (d.getReplies() != null) {
            replyDtos = d.getReplies().stream()
                    .filter(r -> !Boolean.TRUE.equals(r.getIsDeleted()))
                    .map(r -> mapReplyToDto(r, currentUserId))
                    .collect(Collectors.toList());
        }

        boolean hasUpvoted = false;
        if (currentUserId != null && !currentUserId.isBlank()) {
            hasUpvoted = upvoteRepository.existsByUserIdAndTargetTypeAndTargetId(
                    currentUserId, "DISCUSSION", d.getId());
        }

        return DiscussionResponseDto.builder()
                .id(d.getId())
                .courseId(d.getCourseId())
                .sectionId(d.getSectionId())
                .lectureId(d.getLectureId())
                .userId(d.getUserId())
                .userName(d.getUserName())
                .userAvatar(d.getUserAvatar())
                .userRole(d.getUserRole())
                .title(d.getTitle())
                .content(d.getContent())
                .type(d.getType())
                .isPinned(d.getIsPinned())
                .isResolved(d.getIsResolved())
                .isEdited(d.getIsEdited())
                .upvotes(d.getUpvotes())
                .hasUpvoted(hasUpvoted)
                .repliesCount(replyDtos.size())
                .replies(replyDtos)
                .createdAt(d.getCreatedAt())
                .updatedAt(d.getUpdatedAt())
                .build();
    }

    private DiscussionReplyDto mapReplyToDto(DiscussionReply r, String currentUserId) {
        boolean hasUpvoted = false;
        if (currentUserId != null && !currentUserId.isBlank()) {
            hasUpvoted = upvoteRepository.existsByUserIdAndTargetTypeAndTargetId(
                    currentUserId, "REPLY", r.getId());
        }

        return DiscussionReplyDto.builder()
                .id(r.getId())
                .discussionId(r.getDiscussion() != null ? r.getDiscussion().getId() : null)
                .userId(r.getUserId())
                .userName(r.getUserName())
                .userAvatar(r.getUserAvatar())
                .userRole(r.getUserRole())
                .content(r.getContent())
                .isInstructorAnswer(r.getIsInstructorAnswer())
                .isEdited(r.getIsEdited())
                .upvotes(r.getUpvotes())
                .hasUpvoted(hasUpvoted)
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}

