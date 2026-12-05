package com.practice.group.dto.response;

import com.practice.user.dto.response.ProfileReadResponse;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record GroupReadResponse(
        String name,
        Integer budget,
        LocalDate partyDate,
        ProfileReadResponse owner
) {}
