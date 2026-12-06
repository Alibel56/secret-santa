package com.practice.notification.service.impl;

import com.practice.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.notifications.from:}")
    private String from;

    @Value("${spring.mail.username:}")
    private String username;

    @Override
    public void sendVerificationEmail(String email, String token) {
        sendEmail(email, "Secret Santa — подтверждение почты", """
                Скопируй одноразовый токен, чтобы подтвердить почту в Secret Santa.
                Токен действует 30 минут.

                %s
                """.formatted(token));
    }

    @Override
    public void sendDrawCompletedEmail(String email) {
        sendEmail(
                email,
                "Secret Santa — жеребьёвка завершена",
                """
                Жеребьёвка успешно завершена!

                Теперь ты можешь посмотреть результат в приложении Secret Santa.
                """
        );
    }

    @Override
    public void sendNewMessageEmail(String email) {
        sendEmail(
                email,
                "Secret Santa — новое сообщение",
                """
                У тебя новое сообщение в Secret Santa!

                Перейди в приложение, чтобы прочитать его.
                """
        );
    }

    @Override
    public void sendPartyDateReminderEmail(String email, LocalDate partyDate) {
        sendEmail(
                email,
                "Secret Santa — скоро праздник!",
                """
                Напоминаем, что уже завтра состоится ваш Secret Santa!

                Дата праздника: %s

                Не забудь подготовить подарок!
                """.formatted(partyDate)
        );
    }

    private void sendEmail(String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();

        String sender = from.isBlank() ? username : from;
        message.setFrom(sender.isBlank() ? "secret-santa@localhost" : sender);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);

        mailSender.send(message);
    }
}