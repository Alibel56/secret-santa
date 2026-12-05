package com.practice.notification.listener;

import com.practice.notification.event.DrawCompletedEvent;
import com.practice.notification.event.NewChatMessageEvent;
import com.practice.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationEventListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleDrawCompleted(DrawCompletedEvent event) {
        try {
            emailService.sendDrawCompletedEmail(event.email());
        } catch (Exception exception) {
            log.error(
                    "Failed to send draw completed email to {}",
                    event.email(),
                    exception
            );
        }
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNewChatMessage(NewChatMessageEvent event) {
        try {
            emailService.sendNewMessageEmail(event.email());
        } catch (Exception exception) {
            log.error(
                    "Failed to send new message email to {}",
                    event.email(),
                    exception
            );
        }
    }
}