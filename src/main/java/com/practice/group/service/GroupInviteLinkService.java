package com.practice.group.service;

import com.practice.group.dto.response.GroupInviteLinkReadResponse;

import java.util.Optional;
import java.util.UUID;

public interface GroupInviteLinkService {
    GroupInviteLinkReadResponse createInviteLink(UUID groupId);
    GroupInviteLinkReadResponse getInviteLink(UUID groupId);
    void joinByInviteLink(Optional<String> token, Optional<Integer> code);
}
