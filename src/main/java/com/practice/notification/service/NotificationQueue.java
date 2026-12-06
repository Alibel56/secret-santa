package com.practice.notification.service;

import com.practice.group.entity.Group;
import com.practice.group.repository.GroupRepository;
import com.practice.notification.entity.NotificationDelivery;
import com.practice.notification.entity.NotificationType;
import com.practice.notification.repository.NotificationDeliveryRepository;
import com.practice.notification.repository.NotificationLogRepository;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationQueue {

    private final GroupRepository groupRepository;
    private final NotificationDeliveryRepository deliveryRepository;
    private final NotificationLogRepository legacyLogRepository;

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueueDrawCompleted(Group group, UserProfile recipient, UUID drawId) {
        enqueue(group, recipient, NotificationType.DRAW_COMPLETED, drawId.toString(), null);
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void enqueueChatMessage(Group group, UserProfile recipient, UUID messageId) {
        enqueue(group, recipient, NotificationType.NEW_CHAT_MESSAGE, messageId.toString(), null);
    }

    @Transactional
    public void enqueuePartyReminders(UUID groupId, LocalDate partyDate) {
        groupRepository.findByIdForUpdate(groupId)
                .filter(group -> partyDate.equals(group.getPartyDate()))
                .ifPresent(group -> enqueuePartyReminders(group, partyDate));
    }

    private void enqueuePartyReminders(Group group, LocalDate partyDate) {
        Map<UUID, UserProfile> recipients = new LinkedHashMap<>();
        UserProfile owner = group.getOwner();
        recipients.put(owner.getId(), owner);
        group.getMembers().forEach(member -> {
            UserProfile user = member.getUserProfile();
            recipients.put(user.getId(), user);
        });

        String eventKey = partyDate.toString();
        NotificationType type = NotificationType.PARTY_DATE_REMINDER;
        for (UserProfile recipient : recipients.values()) {
            UUID recipientId = recipient.getId();
            if (legacyLogRepository.existsByGroup_IdAndRecipient_IdAndTypeAndEventKey(
                    group.getId(), recipientId, type, eventKey)
                    || deliveryRepository.existsByGroup_IdAndRecipientIdAndTypeAndEventKey(
                    group.getId(), recipientId, type, eventKey)) {
                continue;
            }
            enqueue(group, recipient, type, eventKey, partyDate);
        }
    }

    private void enqueue(Group group, UserProfile recipient, NotificationType type, String eventKey, LocalDate partyDate) {
        var credentials = recipient.getCredentials();
        if (credentials != null && credentials.getEmail() != null && !credentials.getEmail().isBlank()) {
            deliveryRepository.save(new NotificationDelivery(
                    group, recipient.getId(), credentials.getEmail(), type, eventKey, partyDate));
        }
    }
}
