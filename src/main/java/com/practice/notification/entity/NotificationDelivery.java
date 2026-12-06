package com.practice.notification.entity;

import com.practice.group.entity.Group;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "notification_deliveries",
        uniqueConstraints = @UniqueConstraint(name = "uk_notification_delivery_event",
                columnNames = {"group_id", "recipient_id", "type", "event_key"}),
        indexes = @Index(name = "ix_notification_delivery_due", columnList = "next_attempt_at"))
@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationDelivery {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Group group;

    @Column(name = "recipient_id", nullable = false)
    private UUID recipientId;

    @Column(nullable = false)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(name = "event_key", nullable = false)
    private String eventKey;

    private LocalDate partyDate;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(nullable = false)
    private int attempts;

    private Instant sentAt;

    public NotificationDelivery(
            Group group, UUID recipientId, String email, NotificationType type,
            String eventKey, LocalDate partyDate
    ) {
        this.group = group;
        this.recipientId = recipientId;
        this.email = email;
        this.type = type;
        this.eventKey = eventKey;
        this.partyDate = partyDate;
        this.nextAttemptAt = Instant.now();
    }

    public void markSent(Instant now) {
        sentAt = now;
        stop();
    }

    public void retryOrStop(Instant now) {
        attempts++;
        nextAttemptAt = attempts < 5 ? now.plusSeconds(60L << (attempts - 1)) : null;
    }

    public void stop() {
        nextAttemptAt = null;
    }
}
