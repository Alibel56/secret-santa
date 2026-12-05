package com.practice.auth.service.impl;

import com.practice.auth.mapper.CredentialsMapper;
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
import com.practice.user.entity.UserProfile;
import com.practice.user.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.naming.AuthenticationException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthUserService {
    private final UserProfileService userProfileService;
    private final CredentialsRepository credentialsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CredentialsMapper credentialsMapper;

    @Override
    public JwtAuthenticationResponse signIn(LoginRequest request) throws AuthenticationException {
        Credentials credentials = findByCredentials(request);
        return jwtService.generateAuthToken(credentials.getEmail());
    }

    @Override
    public JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) throws Exception {
        String refreshToken = request.refreshToken();
        if (refreshToken != null && jwtService.validateRefreshToken(refreshToken)) {
            Credentials credentials = findByEmail(jwtService.getEmailFromToken(refreshToken));
            return jwtService.refreshBaseToken(credentials.getEmail(),  refreshToken);
        }
        throw new AuthenticationException("Invalid refresh token");
    }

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

        String token = jwtService.generateAuthToken(request.email()).token();

        return RegisterResponse.builder()
                .userId(user.getId())
                .accessToken(token)
                .build();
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