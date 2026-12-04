package com.practice.group.service;

import com.practice.group.dto.response.GroupInvitationReadResponse;

import java.util.List;
import java.util.UUID;

public interface GroupInvitationService {
    void inviteGroupMember(UUID groupId, UUID userId);
    List<GroupInvitationReadResponse> findMySentInvites();
    List<GroupInvitationReadResponse> findMyReceivedInvites();
    void approveInvite(UUID groupId);
    void declineInvite(UUID groupId);
}
