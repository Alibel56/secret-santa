package com.practice.group.service;

import com.practice.group.dto.response.GroupMemberReadResponse;

import java.util.List;
import java.util.UUID;

public interface GroupMemberService {
    List<GroupMemberReadResponse> findGroupMembers(UUID groupId);
    void deleteGroupMember(UUID groupId, UUID memberId);
}
