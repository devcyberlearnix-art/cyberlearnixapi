package com.example.notification.repository;

import com.example.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    @Query(value = "SELECT DISTINCT n.* FROM notifications n JOIN notification_users nu ON n.id = nu.notification_id WHERE CAST(nu.user_id AS text) = CAST(?1 AS text)", nativeQuery = true)
    List<Notification> findByUserIdsContaining(Object userId);

    List<Notification> findByIsDeletedFalse();
}
