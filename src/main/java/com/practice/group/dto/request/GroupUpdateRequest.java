package com.practice.group.dto.request;

import lombok.Builder;

import java.util.UUID;

@Builder
public record GroupUpdateRequest(
        String name,
        UUID owner_id
) {}
