package com.practice.notification.scheduler;

import com.practice.notification.repository.NotificationDeliveryRepository;
import com.practice.notification.service.NotificationDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationDeliveryScheduler {

    private final NotificationDeliveryRepository deliveryRepository;
    private final NotificationDeliveryService deliveryService;

    @Scheduled(
            fixedDelayString = "${app.notifications.delivery-delay-ms:30000}",
            initialDelayString = "${app.notifications.delivery-delay-ms:30000}"
    )
    public void deliverPendingNotifications() {
        for (UUID id : deliveryRepository.findDueIds(Instant.now(), PageRequest.of(0, 50))) {
            try {
                deliveryService.deliver(id);
            } catch (RuntimeException exception) {
                log.error("Unable to process notification {}", id, exception);
            }
        }
    }
}
