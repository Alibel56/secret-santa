package com.practice.auth.service.impl;

import com.practice.auth.entity.Credentials;
import com.practice.auth.repository.CredentialsRepository;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final CredentialsRepository credentialsRepository;

    public UserProfile getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        Credentials credentials = credentialsRepository
                .findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return credentials.getUserProfile();
    }
}
