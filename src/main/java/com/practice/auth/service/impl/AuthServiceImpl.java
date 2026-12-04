package com.practice.auth.service.impl;

import com.practice.user.dto.request.CreateUserRequest;
import com.practice.auth.dto.request.LoginRequest;
import com.practice.auth.dto.request.RefreshTokenRequest;
import com.practice.auth.dto.request.RegisterRequest;
import com.practice.auth.dto.response.JwtAuthenticationResponse;
import com.practice.auth.dto.response.RegisterResponse;
import com.practice.auth.entity.Credentials;
import com.practice.auth.entity.Role;
import com.practice.auth.repository.CredentialsRepository;
import com.practice.auth.security.jwt.JwtService;
import com.practice.auth.service.AuthUserService;
import com.practice.user.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.AuthenticationException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthUserService {
    private final UserProfileService userClient;
    private final CredentialsRepository credentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public JwtAuthenticationResponse signIn(LoginRequest request) throws AuthenticationException {
        Credentials credentials = findByCredentials(request);
        return jwtService.generateAuthToken(credentials.getEmail());
    }

    @Override
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) throws Exception {
        String refreshToken = request.refreshToken();
        if (refreshToken != null && jwtService.validateJwtToken(refreshToken)) {
            Credentials credentials = findByEmail(jwtService.getEmailFromToken(refreshToken));
            return jwtService.refreshBaseToken(credentials.getEmail(),  refreshToken);
        }
        throw new AuthenticationException("Invalid refresh token");
    }

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        if (credentialsRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists");
        }
        UUID userId = UUID.randomUUID();

        Credentials credentials = new Credentials();
        credentials.setUserId(userId);
        credentials.setEmail(request.email());
        credentials.setPasswordHash(
                passwordEncoder.encode(request.password())
        );
        credentials.setRole(Role.PLAYER);
        credentialsRepository.save(credentials);

        CreateUserRequest createUserRequest = CreateUserRequest.builder()
                .id(userId)
                .firstName(request.firstName())
                .lastName(request.lastName())
                .build();

        userClient.createUserProfile(createUserRequest);

        String token = jwtService.generateAuthToken(request.email()).token();
        return RegisterResponse.builder().userId(userId).accessToken(token).build();
    }

    private Credentials findByCredentials(LoginRequest request) throws AuthenticationException {
        Optional<Credentials> optionalCredentials = credentialsRepository.findByEmail(request.email());
        if (optionalCredentials.isPresent()){
            Credentials credentials = optionalCredentials.get();
            if (passwordEncoder.matches(request.password(), credentials.getPasswordHash())){
                return credentials;
            }
        }
        throw new AuthenticationException("Email or Password is not correct!");
    }

    private Credentials findByEmail(String email) throws Exception{
        return credentialsRepository.findByEmail(email)
                .orElseThrow(ChangeSetPersister.NotFoundException::new);
    }
}