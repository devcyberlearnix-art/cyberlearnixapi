package com.example.notification.service;

import com.example.notification.client.CourseClient;
import com.example.notification.dto.CourseNotificationRequest;
import com.example.notification.dto.CourseNotificationResponse;
import com.example.notification.entity.CourseNotification;
import com.example.notification.entity.CourseNotificationDelivery;
import com.example.notification.repository.CourseNotificationDeliveryRepository;
import com.example.notification.repository.CourseNotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CourseNotificationService {

    private final CourseNotificationRepository notificationRepo;
    private final CourseNotificationDeliveryRepository deliveryRepo;
    private final CourseClient courseClient;

    @Transactional
    public CourseNotificationResponse notifyCourse(
            Long courseId,
            CourseNotificationRequest request) {

        UUID notificationId = UUID.randomUUID();

        // ✅ 1. FETCH USERS (REAL)
        List<UUID> users = resolveUsers(courseId, request);

        if (users.isEmpty()) {
            throw new RuntimeException("No users found for course " + courseId);
        }

        // ✅ 2. CHANNELS
        List<String> channels = Optional.ofNullable(request.getChannels())
                .filter(c -> !c.isEmpty())
                .orElse(List.of("EMAIL", "IN_APP"));

        // ✅ 3. SAVE NOTIFICATION
        CourseNotification notification = CourseNotification.builder()
                .id(notificationId)
                .courseId(courseId)
                .title(request.getTitle() != null ? request.getTitle() : "Course Update")
                .message(request.getMessage() != null ? request.getMessage() : "New update published for course " + courseId)
                .status("SENT")
                .createdAt(LocalDateTime.now())
                .channels(channels)
                .build();

        notificationRepo.save(notification);

        // ✅ 4. CREATE DELIVERY (REAL)
        List<CourseNotificationDelivery> deliveries = new ArrayList<>();

        for (UUID user : users) {
            for (String channel : channels) {

                deliveries.add(
                        CourseNotificationDelivery.builder()
                                .id(UUID.randomUUID())
                                .notificationId(notificationId)
                                .userId(user)
                                .channel(channel)
                                .status("DELIVERED")
                                .attemptedAt(LocalDateTime.now())
                                .build()
                );
            }
        }

        deliveryRepo.saveAll(deliveries);

        // ✅ 5. FETCH REAL DATA
        List<CourseNotificationDelivery> saved =
                deliveryRepo.findByNotificationId(notificationId);

        // ✅ 6. RESPONSE (REAL DATA)
        return mapToResponse(notification, saved);
    }

    // =========================
    // DYNAMIC USER RESOLUTION
    // =========================
    private List<UUID> resolveUsers(Long courseId, CourseNotificationRequest request) {

        if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
            return request.getUserIds();
        }

        if (Boolean.TRUE.equals(request.getSendToAll()) || request.getUserIds() == null) {
            try {
                List<UUID> enrolled = courseClient.getEnrolledStudentsByCourseId(courseId);
                if (enrolled != null && !enrolled.isEmpty()) {
                    log.info("Resolved {} enrolled students for courseId={}", enrolled.size(), courseId);
                    return enrolled;
                }
            } catch (Exception e) {
                log.warn("Failed to fetch enrolled students from course-service for courseId={}: {}", courseId, e.getMessage());
            }
        }

        // If no enrolled students found in course-service, return 404 NOT FOUND
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No enrolled students found for course: " + courseId);
    }

    // =========================
    // RESPONSE MAPPING
    // =========================
    private CourseNotificationResponse mapToResponse(
            CourseNotification n,
            List<CourseNotificationDelivery> deliveries) {

        return CourseNotificationResponse.builder()
                .notificationId(n.getId())
                .courseId(n.getCourseId())
                .title(n.getTitle())
                .message(n.getMessage())
                .status(n.getStatus())

                .channels(n.getChannels())

                .targetUsers(
                        deliveries.stream()
                                .map(d -> d.getUserId().toString())
                                .distinct()
                                .toList()
                )

                .deliveryStatuses(
                        deliveries.stream().map(d ->
                                CourseNotificationResponse.DeliveryInfo.builder()
                                        .userId(d.getUserId().toString())
                                        .channel(d.getChannel())
                                        .status(d.getStatus())
                                        .attemptedAt(
                                                d.getAttemptedAt()
                                                        .atZone(ZoneId.systemDefault())
                                                        .toInstant()
                                        )
                                        .build()
                        ).toList()
                )
                .build();
    }
}
