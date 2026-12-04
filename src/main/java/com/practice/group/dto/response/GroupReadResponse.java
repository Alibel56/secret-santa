package com.practice.group.dto.response;

import com.practice.user.entity.UserProfile;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record GroupReadResponse(
        String name,
        Integer budget,
        LocalDate partyDate,
        UserProfile owner
) {}
