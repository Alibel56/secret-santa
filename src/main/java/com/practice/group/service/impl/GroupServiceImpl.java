package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.group.dto.request.GroupCreateRequest;
import com.practice.group.dto.request.GroupUpdateRequest;
import com.practice.group.dto.response.GroupReadResponse;
import com.practice.group.entity.Group;
import com.practice.group.entity.GroupMember;
import com.practice.group.entity.GroupRole;
import com.practice.group.mapper.GroupMapper;
import com.practice.group.repository.GroupRepository;
import com.practice.group.service.GroupService;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final GroupMapper groupMapper;
    private final CurrentUserService currentUserService;

    @Override
    public void createGroup(GroupCreateRequest request) {
        UserProfile currentUser = currentUserService.getCurrentUser();
        Group group = groupMapper.toEntity(request);

        GroupMember member = new GroupMember();
        member.setGroup(group);
        member.setUserProfile(currentUser);
        member.setRole(GroupRole.ADMIN);
        member.setJoinedAt(LocalDateTime.now());

        group.setOwner(currentUser);
        group.getMembers().add(member);
        currentUser.getOwnedGroups().add(group);
        currentUser.getGroupMemberships().add(member);

        groupRepository.save(group);
    }

    @Override
    public void deleteGroup(UUID groupId){
        UserProfile currentUser = currentUserService.getCurrentUser();
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can delete the group");
        }
        groupRepository.delete(group);
    }

    @Override
    public void updateGroup(UUID groupId, GroupUpdateRequest request) {
        UserProfile currentUser = currentUserService.getCurrentUser();
        Group group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can update the group");
        }
        UUID newOwnerId = request.owner_id();
        if (newOwnerId != null && !newOwnerId.equals(currentUser.getId())) {
            GroupMember newOwner = group.getMembers().stream()
                    .filter(member -> member.getUserProfile().getId().equals(newOwnerId))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException("New owner must be a member of the group"));

            group.getMembers().stream()
                    .filter(member -> member.getUserProfile().getId().equals(currentUser.getId()))
                    .findFirst()
                    .ifPresent(member -> member.setRole(GroupRole.PLAYER));
            newOwner.setRole(GroupRole.ADMIN);
            group.setOwner(newOwner.getUserProfile());
        }
        groupMapper.updateEntity(request, group);
        groupRepository.save(group);
    }

    @Override
    public List<GroupReadResponse> findMyGroups() {
        UserProfile currentUser = currentUserService.getCurrentUser();

        return currentUser.getGroupMemberships().stream()
                .map(GroupMember::getGroup)
                .map(groupMapper::toResponse)
                .collect(Collectors.toList());
    }
}
