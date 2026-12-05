package com.practice.group.service;

import com.practice.group.dto.request.GroupCreateRequest;
import com.practice.group.dto.request.GroupUpdateRequest;
import com.practice.group.dto.response.GroupReadResponse;

import java.util.List;
import java.util.UUID;

public interface GroupService {
    void createGroup(GroupCreateRequest request);
    void deleteGroup(UUID groupId);
    void updateGroup(UUID groupId, GroupUpdateRequest request);
    List<GroupReadResponse> findMyGroups();
}
