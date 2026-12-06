package com.practice.group.dto.response;

import com.practice.group.entity.GroupRole;

import java.util.UUID;

public record GroupMemberReadResponse(
        UUID id,
        UUID userId,
        String groupName,
        String firstName,
        String lastName,
        GroupRole role
) {}
