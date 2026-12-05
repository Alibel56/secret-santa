package com.practice.group.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.util.UUID;

@Builder
public record GroupUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*")
        @Size(max = 100) String name,

        UUID owner_id
) {}
