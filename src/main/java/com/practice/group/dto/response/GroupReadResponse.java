package com.practice.group.dto.response;

import com.practice.user.dto.response.ProfileReadResponse;
import lombok.Builder;

import java.time.LocalDate;
import java.util.UUID;

@Builder
public record GroupReadResponse(
        UUID id,
        String name,
        Integer budget,
        LocalDate partyDate,
        ProfileReadResponse owner
) {}
