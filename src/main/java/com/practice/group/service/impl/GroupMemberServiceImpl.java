package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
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

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupMemberServiceImpl implements GroupMemberService {

    private final GroupRepository groupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final GroupMemberMapper groupMemberMapper;
    private final CurrentUserService currentUserService;

    @Override
    public List<GroupMemberReadResponse> findGroupMembers(UUID groupId){
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("group not found"));

        List<GroupMember> members = group.getMembers();

        if (!isInGroup(members, currentUser)) {
            throw new RuntimeException("user is not in group");
        }

        return members.stream()
                .map(groupMemberMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteGroupMember(UUID groupId, UUID memberId){
        UserProfile currentUser = currentUserService.getCurrentUser();

        GroupMember member = groupMemberRepository.findById(memberId)
                .orElseThrow(() -> new RuntimeException("member not found"));

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("group not found"));

        if(group.getOwner().equals(currentUser)) {
            if(member.getGroup().equals(group)) {
                member.getUserProfile().getGroupMemberships().remove(member);
                group.getMembers().remove(member);
                groupMemberRepository.delete(member);
            }
            throw new RuntimeException("user is not in group");
        }

        throw new RuntimeException("you are not owner of this group");
    }

    public boolean isInGroup(List<GroupMember> members , UserProfile member) {
        for (GroupMember groupMember : members) {
            if (groupMember.getUserProfile().equals(member)) {
                return true;
            }
        }
        return false;
    }
}
