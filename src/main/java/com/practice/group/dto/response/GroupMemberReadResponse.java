package com.practice.group.dto.response;

import com.practice.group.entity.GroupRole;

public record GroupMemberReadResponse(
        String groupName,
        String firstName,
        String lastName,
        GroupRole role
) {}
