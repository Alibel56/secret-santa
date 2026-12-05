package com.practice.notification.repository;

import com.practice.notification.entity.NotificationLog;
import com.practice.notification.entity.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface NotificationLogRepository
        extends JpaRepository<NotificationLog, UUID> {

    boolean existsByGroup_IdAndRecipient_IdAndTypeAndEventKey(
            UUID groupId,
            UUID recipientId,
            NotificationType type,
            String eventKey
    );
}