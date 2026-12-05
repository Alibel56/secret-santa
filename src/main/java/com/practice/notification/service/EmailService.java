package com.practice.notification.service;

import java.time.LocalDate;

public interface EmailService {

    void sendDrawCompletedEmail(String email);

    void sendNewMessageEmail(String email);

    void sendPartyDateReminderEmail(String email, LocalDate partyDate);
}
