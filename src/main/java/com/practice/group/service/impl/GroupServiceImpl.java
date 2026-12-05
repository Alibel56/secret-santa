package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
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
                .orElseThrow(() -> new RuntimeException("group not found"));

        if (group.getOwner().equals(currentUser)) {
            groupRepository.delete(group);
        }
        throw new RuntimeException("you are not owner of this group");
    }

    @Override
    public void updateGroup(UUID groupId, GroupUpdateRequest request) {
        UserProfile currentUser = currentUserService.getCurrentUser();
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("group not found"));

        if (group.getOwner().equals(currentUser)) {
            groupMapper.updateEntity(request, group);
            if(request.owner() != null){
                currentUser.getOwnedGroups().remove(group);
            }
            groupRepository.save(group);
        }
        throw new RuntimeException("you are not owner of this group");
    }

    @Override
    public List<GroupReadResponse> findMyGroups() {
        UserProfile currentUser = currentUserService.getCurrentUser();

        return groupRepository.findAllByOwner(currentUser).stream()
                .map(groupMapper::toResponse)
                .collect(Collectors.toList());
    }
}
