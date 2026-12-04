package com.practice.group.dto.response;

import com.practice.group.entity.InvitationStatus;

public record GroupInvitationReadResponse(
        String groupName,
        InvitationStatus status
) {}
