package com.practice.user.dto.request;

import lombok.Builder;

import java.util.UUID;

@Builder
public record CreateUserRequest(
        String firstName,
        String lastName
) {}