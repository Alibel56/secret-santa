package com.practice.notification.schedular;

import com.practice.group.entity.Group;
import com.practice.group.entity.GroupMember;
import com.practice.group.repository.GroupRepository;
import com.practice.notification.entity.NotificationLog;
import com.practice.notification.entity.NotificationType;
import com.practice.notification.repository.NotificationLogRepository;
import com.practice.notification.service.EmailService;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class PartyDateReminderScheduler {

    private static final String REMINDER_ZONE = "Asia/Almaty";

    private final GroupRepository groupRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final EmailService emailService;

    @Scheduled(
            cron = "0 0 9 * * *",
            zone = REMINDER_ZONE
    )
    @Transactional
    public void sendPartyDateReminders() {
        LocalDate tomorrow = LocalDate.now(ZoneId.of(REMINDER_ZONE)).plusDays(1);

        List<Group> groups =
                groupRepository.findByPartyDate(tomorrow);

        for (Group group : groups) {
            Map<UUID, UserProfile> recipients = collectRecipients(group);

            for (UserProfile recipient : recipients.values()) {
                String eventKey = group.getPartyDate().toString();

                boolean alreadySent =
                        notificationLogRepository
                                .existsByGroup_IdAndRecipient_IdAndTypeAndEventKey(
                                        group.getId(),
                                        recipient.getId(),
                                        NotificationType.PARTY_DATE_REMINDER,
                                        eventKey
                                );

                if (alreadySent) {
                    continue;
                }

                try {
                    String email = recipient.getCredentials().getEmail();

                    emailService.sendPartyDateReminderEmail(
                            email,
                            group.getPartyDate()
                    );

                    NotificationLog notificationLog = NotificationLog.builder()
                            .group(group)
                            .recipient(recipient)
                            .type(NotificationType.PARTY_DATE_REMINDER)
                            .eventKey(eventKey)
                            .build();

                    notificationLogRepository.save(notificationLog);

                } catch (Exception exception) {
                    log.error(
                            "Failed to send party date reminder to user {}",
                            recipient.getId(),
                            exception
                    );
                }
            }
        }
    }

    private Map<UUID, UserProfile> collectRecipients(Group group) {
        Map<UUID, UserProfile> recipients = new LinkedHashMap<>();

        UserProfile owner = group.getOwner();

        if (owner != null && owner.getCredentials() != null) {
            recipients.put(owner.getId(), owner);
        }

        for (GroupMember member : group.getMembers()) {
            UserProfile user = member.getUserProfile();

            if (user != null && user.getCredentials() != null) {
                recipients.put(user.getId(), user);
            }
        }

        return recipients;
    }
}