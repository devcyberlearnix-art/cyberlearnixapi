package com.lms.aiservice.service;

import com.lms.aiservice.client.LmsCourseClient;
import com.lms.aiservice.entity.AiConversation;
import com.lms.aiservice.exception.ConversationNotFoundException;
import com.lms.aiservice.exception.EnrollmentRequiredException;
import com.lms.aiservice.exception.UnauthorizedAccessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class StudentAuthorizationService {

    private final LmsCourseClient courseClient;

    /**
     * Validates that the authenticated student is actively enrolled in the requested course.
     * Enforces the non-negotiable Course-Only and Student Data Isolation governance policy.
     *
     * @param studentId Authenticated student UUID
     * @param courseId Requested course ID
     * @param bearerToken Student's validated bearer token for downstream API calls
     */
    public void validateEnrollment(UUID studentId, Long courseId, String bearerToken) {
        if (studentId == null || courseId == null) {
            throw new IllegalArgumentException("Student ID and Course ID must not be null");
        }

        boolean enrolled = courseClient.isStudentEnrolled(courseId, studentId, bearerToken);
        if (!enrolled) {
            log.warn("Access denied: student '{}' is not enrolled in course '{}'", studentId, courseId);
            throw new EnrollmentRequiredException("Student is not enrolled in course " + courseId + ". Active course enrollment is strictly required to access AI learning assistance.");
        }
    }

    /**
     * Validates that the authenticated student is the exclusive owner of the requested conversation.
     * Prevents cross-student IDOR attacks.
     *
     * @param conversation AiConversation entity
     * @param studentId Authenticated student UUID
     */
    public void validateConversationOwnership(AiConversation conversation, UUID studentId) {
        if (conversation == null) {
            throw new ConversationNotFoundException("Conversation not found");
        }
        if (!conversation.getStudentId().equals(studentId)) {
            log.warn("IDOR violation attempt: student '{}' tried to access conversation '{}' owned by '{}'",
                    studentId, conversation.getConversationUuid(), conversation.getStudentId());
            // Return NOT_FOUND rather than FORBIDDEN to prevent IDOR resource enumeration
            throw new ConversationNotFoundException("Conversation not found: " + conversation.getConversationUuid());
        }
    }
}

