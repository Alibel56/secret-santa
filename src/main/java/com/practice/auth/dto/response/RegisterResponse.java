package com.practice.auth.dto.response;

import lombok.Builder;

import java.util.UUID;

@Builder
public record RegisterResponse(
        UUID userId,
        boolean emailVerificationRequired
) {}