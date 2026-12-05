package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.group.dto.response.GroupMemberReadResponse;
import com.practice.group.entity.Group;
import com.practice.group.entity.GroupMember;
import com.practice.group.mapper.GroupMemberMapper;
import com.practice.group.repository.GroupMemberRepository;
import com.practice.group.repository.GroupRepository;
import com.practice.group.service.GroupMemberService;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupMemberServiceImpl implements GroupMemberService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final CurrentUserService currentUserService;

    @Override
    public List<GroupMemberReadResponse> findGroupMembers(UUID groupId){
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        List<GroupMember> members = group.getMembers();

        if (!isInGroup(members, currentUser)) {
            throw new ResourceNotFoundException("user is not in group");
        }

        return members.stream()
                .map(groupMemberMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteGroupMember(UUID groupId, UUID memberId){
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can remove members");
        }
        GroupMember member = groupMemberRepository.findById(memberId)
                .orElseThrow(() -> new ResourceNotFoundException("member not found"));

        if (!member.getGroup().getId().equals(groupId)) {
            throw new IllegalArgumentException("Member does not belong to this group");
        }
        if (member.getUserProfile().getId().equals(group.getOwner().getId())) {
            throw new IllegalArgumentException("Group owner cannot be removed");
        }
        group.getMembers().removeIf(candidate -> candidate.getId().equals(memberId));
    }

    public boolean isInGroup(List<GroupMember> members , UserProfile member) {
        for (GroupMember groupMember : members) {
            if (groupMember.getUserProfile().getId().equals(member.getId())) {
                return true;
            }
        }
        return false;
    }
}
