package com.practice.auth.entity;

import com.practice.user.entity.UserProfile;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(name = "credentials")
public class Credentials {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private UserProfile userProfile;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private boolean verified;

    @Column(length = 64)
    private String emailVerificationTokenHash;

    private Instant emailVerificationExpiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public boolean requiresEmailVerification() {
        return !verified && emailVerificationExpiresAt != null;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}