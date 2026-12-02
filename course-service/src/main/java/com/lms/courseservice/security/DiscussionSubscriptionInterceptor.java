package com.lms.courseservice.security;

import com.lms.courseservice.entity.Course;
import com.lms.courseservice.repository.CourseRepository;
import com.lms.courseservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * WebSocket & STOMP Channel Interceptor for Classroom Discussions.
 * Enforces JWT authentication on CONNECT and enrollment authorization on SUBSCRIBE.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DiscussionSubscriptionInterceptor implements ChannelInterceptor {

    private static final Pattern COURSE_TOPIC_PATTERN = Pattern.compile("^/topic/courses[./](?<courseId>\\d+)");

    private final JwtUtil jwtUtil;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (StompCommand.CONNECT.equals(command)) {
            handleConnect(accessor);
        } else if (StompCommand.SUBSCRIBE.equals(command)) {
            handleSubscribe(accessor);
        }

        return message;
    }

    private void handleConnect(StompHeaderAccessor accessor) {
        String token = resolveToken(accessor);
        if (token != null) {
            if (isTokenRevoked(token)) {
                log.warn("STOMP CONNECT rejected: Token has been revoked/blacklisted in Redis");
                throw new AccessDeniedException("Token has been revoked, please login again");
            }
            if (jwtUtil.validateToken(token)) {
                try {
                    UUID userId = jwtUtil.extractUserId(token);
                    String role = jwtUtil.extractRole(token);
                    String springRole = JwtUtil.toSpringSecurityRole(role);
                    List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + springRole));
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userId, token, authorities);
                    accessor.setUser(auth);
                    log.info("STOMP CONNECT authenticated: userId={}, role={}", userId, springRole);
                } catch (Exception e) {
                    log.warn("Failed to extract principal from valid token in STOMP CONNECT: {}", e.getMessage());
                }
            } else {
                log.warn("STOMP CONNECT with invalid/expired token");
            }
        } else {
            log.debug("STOMP CONNECT without token");
        }
    }

    private void handleSubscribe(StompHeaderAccessor accessor) {
        String destination = accessor.getDestination();
        if (destination == null) {
            return;
        }

        Matcher matcher = COURSE_TOPIC_PATTERN.matcher(destination);
        if (!matcher.find()) {
            // General or other non-course topics
            return;
        }

        Long courseId;
        try {
            courseId = Long.parseLong(matcher.group("courseId"));
        } catch (NumberFormatException e) {
            log.warn("Invalid courseId in STOMP destination: {}", destination);
            throw new AccessDeniedException("Invalid course topic destination: " + destination);
        }

        Principal principal = accessor.getUser();
        UUID userId = null;
        String userRole = null;

        if (principal instanceof Authentication auth && auth.isAuthenticated()) {
            if (auth.getCredentials() instanceof String tok && isTokenRevoked(tok)) {
                log.warn("STOMP SUBSCRIBE rejected: Token has been revoked/blacklisted");
                throw new AccessDeniedException("Token has been revoked, please login again");
            }
            Object p = auth.getPrincipal();
            if (p instanceof UUID u) {
                userId = u;
            } else if (p != null) {
                try {
                    userId = UUID.fromString(p.toString());
                } catch (Exception ignored) {}
            }
            userRole = auth.getAuthorities().stream()
                    .map(a -> a.getAuthority())
                    .findFirst()
                    .orElse(null);
        }

        // Fallback: check if Authorization header is supplied on SUBSCRIBE frame
        if (userId == null) {
            String token = resolveToken(accessor);
            if (token != null) {
                if (isTokenRevoked(token)) {
                    log.warn("STOMP SUBSCRIBE rejected: Token has been revoked/blacklisted");
                    throw new AccessDeniedException("Token has been revoked, please login again");
                }
                if (jwtUtil.validateToken(token)) {
                    try {
                        userId = jwtUtil.extractUserId(token);
                        userRole = jwtUtil.extractRole(token);
                    } catch (Exception ignored) {}
                }
            }
        }

        if (userId == null) {
            log.warn("Unauthenticated client attempted to subscribe to private course discussion topic: {}", destination);
            throw new AccessDeniedException("Authentication required to subscribe to course discussions");
        }

        // Authorization check: Admins have platform-wide access
        if (userRole != null && (userRole.contains("ADMIN") || userRole.contains("MAIN_ADMIN") || userRole.contains("SUB_ADMIN"))) {
            log.info("Admin authorized for discussion subscription: userId={}, courseId={}", userId, courseId);
            return;
        }

        // Instructor ownership check
        Course course = courseRepository.findById(courseId).orElse(null);
        if (course != null && course.getInstructorId() != null && course.getInstructorId().equals(userId)) {
            log.info("Instructor authorized for own course discussion subscription: userId={}, courseId={}", userId, courseId);
            return;
        }

        // Student enrollment check
        boolean isEnrolled = enrollmentRepository.existsByStudentIdAndCourseId(userId, courseId);
        if (isEnrolled) {
            log.info("Enrolled student authorized for discussion subscription: userId={}, courseId={}", userId, courseId);
            return;
        }

        log.warn("Subscription denied: User {} is not enrolled in course {}", userId, courseId);
        throw new AccessDeniedException("Access denied: You are not enrolled in course " + courseId);
    }

    private String resolveToken(StompHeaderAccessor accessor) {
        List<String> headers = accessor.getNativeHeader("Authorization");
        if (headers == null || headers.isEmpty()) {
            headers = accessor.getNativeHeader("token");
        }
        if (headers == null || headers.isEmpty()) {
            headers = accessor.getNativeHeader("access_token");
        }
        if (headers != null && !headers.isEmpty()) {
            String raw = headers.get(0);
            if (raw != null) {
                raw = raw.trim();
                if (raw.startsWith("Bearer ")) {
                    return raw.substring(7).trim();
                }
                return raw;
            }
        }
        return null;
    }

    private boolean isTokenRevoked(String token) {
        if (redisTemplate != null && token != null && !token.isBlank()) {
            try {
                return Boolean.TRUE.equals(redisTemplate.hasKey("blacklist:token:" + token));
            } catch (Exception e) {
                log.warn("Redis token blacklist check failed: {}", e.getMessage());
            }
        }
        return false;
    }
}

