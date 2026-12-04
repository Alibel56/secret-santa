package com.practice.auth.controller;

import com.practice.auth.dto.request.LoginRequest;
import com.practice.auth.dto.request.RefreshTokenRequest;
import com.practice.auth.dto.request.RegisterRequest;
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
import com.practice.auth.service.AuthUserService;

import javax.naming.AuthenticationException;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController{

    public final AuthUserService authService;

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @RequestBody @Valid RegisterRequest request) {

        RegisterResponse response =
                authService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<JwtAuthenticationResponse> login(@RequestBody LoginRequest request){
        try {
            JwtAuthenticationResponse response = authService.signIn(request);
            return ResponseEntity.ok(response);
        } catch (AuthenticationException e) {
            throw new RuntimeException("Authentication Failed" + e.getMessage());
        }
    }

    @PostMapping("/refresh")
    public JwtAuthenticationResponse refreshToken(@RequestBody RefreshTokenRequest request){
        try {
            return authService.refreshToken(request);
        } catch (Exception e) {
            throw new RuntimeException("Refresh Token Failed" + e.getMessage());
        }
    }
}