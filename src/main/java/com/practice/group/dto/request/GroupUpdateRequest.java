package com.practice.group.dto.request;

import com.practice.user.entity.UserProfile;
import lombok.Builder;

@Builder
public record GroupUpdateRequest(
        String name,
        String description,
        UserProfile owner
) {}
