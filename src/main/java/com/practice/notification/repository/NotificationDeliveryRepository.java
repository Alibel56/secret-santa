package com.practice.notification.repository;

import com.practice.notification.entity.NotificationDelivery;
import com.practice.notification.entity.NotificationType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationDeliveryRepository extends JpaRepository<NotificationDelivery, UUID> {

    @Query("""
            select d.id from NotificationDelivery d where d.nextAttemptAt <= :now
            order by d.nextAttemptAt, d.id
            """)
    List<UUID> findDueIds(@Param("now") Instant now, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from NotificationDelivery d where d.id = :id")
    Optional<NotificationDelivery> findByIdForUpdate(@Param("id") UUID id);

    boolean existsByGroup_IdAndRecipientIdAndTypeAndEventKey(
            UUID groupId, UUID recipientId, NotificationType type, String eventKey
    );
}
