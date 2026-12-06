package com.practice.auth.controller;

import com.practice.auth.dto.request.LoginRequest;
import com.practice.auth.dto.request.RefreshTokenRequest;
import com.practice.auth.dto.request.RegisterRequest;
import com.practice.auth.dto.request.ResendEmailVerificationRequest;
import com.practice.auth.dto.request.VerifyEmailRequest;
import com.practice.auth.service.EmailVerificationService;
import com.practice.auth.dto.response.JwtAuthenticationResponse;
import com.practice.auth.dto.response.RegisterResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.practice.auth.service.AuthUserService;


@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController{

    private final AuthUserService authService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/verify-email")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyEmail(@RequestBody @Valid VerifyEmailRequest request) {
        emailVerificationService.verify(request);
    }

    @PostMapping("/resend-verification")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void resendVerification(@RequestBody @Valid ResendEmailVerificationRequest request) {
        emailVerificationService.resend(request.email());
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(
            @RequestBody @Valid LoginRequest request) throws javax.naming.AuthenticationException {
        return ResponseEntity.ok(authService.signIn(request));
    }

    @PostMapping("/refresh")
    public JwtAuthenticationResponse refreshToken(
            @RequestBody @Valid RefreshTokenRequest request) throws javax.naming.AuthenticationException {
        return authService.refreshToken(request);
    }
}