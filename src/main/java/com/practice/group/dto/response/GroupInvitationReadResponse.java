package com.practice.group.dto.response;

import com.practice.group.entity.InvitationStatus;

import java.util.UUID;

public record GroupInvitationReadResponse(
        UUID groupId,
        String groupName,
        InvitationStatus status
) {}
