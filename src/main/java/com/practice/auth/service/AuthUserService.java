package com.practice.auth.service;

import com.practice.auth.dto.request.LoginRequest;
import com.practice.auth.dto.request.RefreshTokenRequest;
import com.practice.auth.dto.request.RegisterRequest;
import com.practice.auth.dto.response.JwtAuthenticationResponse;
import com.practice.auth.dto.response.RegisterResponse;

import javax.naming.AuthenticationException;

public interface AuthUserService {
    JwtAuthenticationResponse signIn(LoginRequest request) throws AuthenticationException;
    JwtAuthenticationResponse refreshToken(RefreshTokenRequest request) throws AuthenticationException;
    RegisterResponse register(RegisterRequest request);
}