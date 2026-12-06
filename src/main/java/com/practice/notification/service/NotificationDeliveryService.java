package com.practice.notification.service;

import com.practice.chat.repository.ChatMessageRepository;
import com.practice.draw.entity.DrawStatus;
import com.practice.draw.repository.DrawRepository;
import com.practice.notification.entity.NotificationDelivery;
import com.practice.notification.repository.NotificationDeliveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationDeliveryService {

    public static final String PARTY_ZONE = "Asia/Almaty";

    private final NotificationDeliveryRepository deliveryRepository;
    private final EmailService emailService;
    private final DrawRepository drawRepository;
    private final ChatMessageRepository messageRepository;

    @Transactional
    public void deliver(UUID id) {
        NotificationDelivery delivery = deliveryRepository.findByIdForUpdate(id).orElse(null);
        Instant now = Instant.now();
        if (delivery == null || delivery.getNextAttemptAt() == null || delivery.getNextAttemptAt().isAfter(now)) {
            return;
        }

        if (!isCurrent(delivery)) {
            delivery.stop();
            return;
        }

        try {
            switch (delivery.getType()) {
                case DRAW_COMPLETED -> emailService.sendDrawCompletedEmail(delivery.getEmail());
                case NEW_CHAT_MESSAGE -> emailService.sendNewMessageEmail(delivery.getEmail());
                case PARTY_DATE_REMINDER -> emailService.sendPartyDateReminderEmail(
                        delivery.getEmail(), delivery.getPartyDate());
            }
            delivery.markSent(Instant.now());
        } catch (MailException exception) {
            delivery.retryOrStop(Instant.now());
            log.warn("Delivery {} of type {} failed on attempt {}, retry scheduled: {}",
                    id, delivery.getType(), delivery.getAttempts(), delivery.getNextAttemptAt() != null, exception);
        }
    }

    private boolean isCurrent(NotificationDelivery delivery) {
        return switch (delivery.getType()) {
            case DRAW_COMPLETED -> drawRepository.findById(UUID.fromString(delivery.getEventKey()))
                    .filter(draw -> draw.getStatus() == DrawStatus.COMPLETED).isPresent();
            case NEW_CHAT_MESSAGE -> messageRepository.existsById(UUID.fromString(delivery.getEventKey()));
            case PARTY_DATE_REMINDER -> isReminderCurrent(delivery);
        };
    }

    private boolean isReminderCurrent(NotificationDelivery delivery) {
        LocalDate tomorrow = LocalDate.now(ZoneId.of(PARTY_ZONE)).plusDays(1);
        var group = delivery.getGroup();
        UUID recipientId = delivery.getRecipientId();
        return tomorrow.equals(delivery.getPartyDate())
                && tomorrow.equals(group.getPartyDate())
                && (recipientId.equals(group.getOwner().getId()) || group.getMembers().stream()
                .anyMatch(member -> recipientId.equals(member.getUserProfile().getId())));
    }
}
