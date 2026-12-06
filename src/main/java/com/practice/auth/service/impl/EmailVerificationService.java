package com.practice.auth.service;

import com.practice.auth.dto.request.VerifyEmailRequest;
import com.practice.auth.entity.Credentials;
import com.practice.auth.repository.CredentialsRepository;
import com.practice.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionalEventListener;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private static final Duration TOKEN_LIFETIME = Duration.ofMinutes(30);
    private static final Duration RESEND_COOLDOWN = Duration.ofMinutes(1);
    private final SecureRandom random = new SecureRandom();

    private final CredentialsRepository credentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher events;
    private final EmailService emailService;

    @Transactional(propagation = Propagation.MANDATORY)
    public void issueToken(Credentials credentials) {
        byte[] randomBytes = new byte[32];
        random.nextBytes(randomBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
        credentials.setEmailVerificationTokenHash(hashToken(token));
        credentials.setEmailVerificationExpiresAt(Instant.now().plus(TOKEN_LIFETIME));
        events.publishEvent(new VerificationMail(credentials.getId(), credentials.getEmail(), token));
    }

    @Transactional
    public void verify(VerifyEmailRequest request) {
        Credentials credentials = credentialsRepository.findByEmailForUpdate(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid or expired verification token"));
        Instant expiresAt = credentials.getEmailVerificationExpiresAt();
        String storedHash = credentials.getEmailVerificationTokenHash();
        if (!credentials.requiresEmailVerification() || !expiresAt.isAfter(Instant.now())
                || storedHash == null || !MessageDigest.isEqual(
                        storedHash.getBytes(StandardCharsets.US_ASCII),
                        hashToken(request.token()).getBytes(StandardCharsets.US_ASCII))
                || !passwordEncoder.matches(request.password(), credentials.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid or expired verification token");
        }

        credentials.setVerified(true);
        credentials.setEmailVerificationTokenHash(null);
        credentials.setEmailVerificationExpiresAt(null);
    }

    @Transactional
    public void resend(String email) {
        Instant now = Instant.now();
        credentialsRepository.findByEmailForUpdate(email)
                .filter(Credentials::requiresEmailVerification)
                .filter(credentials -> !credentials.getEmailVerificationExpiresAt()
                        .minus(TOKEN_LIFETIME).plus(RESEND_COOLDOWN).isAfter(now))
                .ifPresent(this::issueToken);
    }

    @TransactionalEventListener
    public void sendVerificationMail(VerificationMail mail) {
        try {
            emailService.sendVerificationEmail(mail.email(), mail.token());
        } catch (MailException failure) {
            log.warn("Email verification could not be sent for credentials {} ({})",
                    mail.credentialsId(), failure.getClass().getSimpleName());
        }
    }

    private String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    public record VerificationMail(UUID credentialsId, String email, String token) {
        @Override
        public String toString() {
            return "VerificationMail[credentialsId=" + credentialsId + "]";
        }
    }
}
