package com.practice.auth.service.impl;

import com.practice.auth.mapper.CredentialsMapper;
import com.practice.user.dto.request.CreateUserRequest;
import com.practice.auth.dto.request.LoginRequest;
import com.practice.auth.dto.request.RefreshTokenRequest;
import com.practice.auth.dto.request.RegisterRequest;
import com.practice.auth.dto.response.JwtAuthenticationResponse;
import com.practice.auth.dto.response.RegisterResponse;
import com.practice.auth.entity.Credentials;
import com.practice.auth.repository.CredentialsRepository;
import com.practice.auth.security.jwt.JwtService;
import com.practice.auth.service.AuthUserService;
import com.practice.auth.service.EmailVerificationService;
import com.practice.user.entity.UserProfile;
import com.practice.user.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.AuthenticationException;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthUserService {
    private final UserProfileService userProfileService;
    private final CredentialsRepository credentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CredentialsMapper credentialsMapper;
    private final EmailVerificationService emailVerificationService;

    @Override
    public JwtAuthenticationResponse signIn(LoginRequest request) throws AuthenticationException {
        Credentials credentials = requireVerified(findByCredentials(request));
        return jwtService.generateAuthToken(credentials.getEmail());
    }

    @Override
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) throws AuthenticationException {
        String refreshToken = request.refreshToken();
        if (refreshToken != null && jwtService.validateRefreshToken(refreshToken)) {
            Credentials credentials = requireVerified(findByEmail(jwtService.getEmailFromToken(refreshToken)));
            return jwtService.refreshBaseToken(credentials.getEmail(),  refreshToken);
        }
        throw new AuthenticationException("Invalid refresh token");
    }

    @Override
    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        if (credentialsRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email already exists");
        }

        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();
        UserProfile user = userProfileService.createUserProfile(createUserRequest);

        String passwordHash = passwordEncoder.encode(request.password());

        Credentials credentials = credentialsMapper.toEntity(
                request,
                passwordHash,
                user
        );

        user.setCredentials(credentials);
        credentialsRepository.save(credentials);

        emailVerificationService.issueToken(credentials);

        return RegisterResponse.builder()
                .userId(user.getId())
                .emailVerificationRequired(true)
                .build();
    }

    private Credentials findByCredentials(LoginRequest request) throws AuthenticationException {
        return credentialsRepository.findByEmail(request.email())
                .filter(credentials -> passwordEncoder.matches(request.password(), credentials.getPasswordHash()))
                .orElseThrow(() -> new AuthenticationException("Email or Password is not correct!"));
    }

    private Credentials requireVerified(Credentials credentials) throws AuthenticationException {
        if (credentials.requiresEmailVerification()) {
            throw new AuthenticationException("Email verification required");
        }
        return credentials;
    }

    private Credentials findByEmail(String email) throws AuthenticationException{
        return credentialsRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException("Invalid refresh token"));
    }
}