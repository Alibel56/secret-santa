package com.practice.notification.scheduler;

import com.practice.group.repository.GroupRepository;
import com.practice.notification.service.NotificationQueue;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;

import static com.practice.notification.service.NotificationDeliveryService.PARTY_ZONE;

@Component
@RequiredArgsConstructor
@Slf4j
public class PartyDateReminderScheduler {

    private final GroupRepository groupRepository;
    private final NotificationQueue notificationQueue;

    @Scheduled(cron = "${app.notifications.reminder-cron:0 */15 9-23 * * *}", zone = PARTY_ZONE)
    public void sendPartyDateReminders() {
        LocalDate tomorrow = LocalDate.now(ZoneId.of(PARTY_ZONE)).plusDays(1);
        for (UUID groupId : groupRepository.findIdsByPartyDate(tomorrow)) {
            try {
                notificationQueue.enqueuePartyReminders(groupId, tomorrow);
            } catch (RuntimeException exception) {
                log.error("Unable to queue party reminders for group {}", groupId, exception);
            }
        }
    }
}
