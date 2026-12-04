package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.group.dto.response.GroupInvitationReadResponse;
import com.practice.group.entity.*;
import com.practice.group.mapper.GroupInvitationMapper;
import com.practice.group.repository.GroupInvitationRepository;
import com.practice.group.repository.GroupMemberRepository;
import com.practice.group.repository.GroupRepository;
import com.practice.group.service.GroupInvitationService;
import com.practice.user.entity.UserProfile;
import com.practice.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GroupInvitationServiceImpl implements GroupInvitationService {

    private final GroupInvitationRepository groupInvitationRepository;
    private final GroupInvitationMapper groupInvitationMapper;
    private final UserProfileRepository userProfileRepository;
    private final GroupRepository groupRepository;
    private final CurrentUserService currentUserService;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public void inviteGroupMember(UUID groupId, UUID userId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        UserProfile invitedUser = userProfileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        GroupInvitation groupInvitation = new GroupInvitation();
        groupInvitation.setGroup(group);
        groupInvitation.setInvitedUser(invitedUser);
        groupInvitation.setInvitedByUser(currentUser);
        groupInvitation.setExpiresAt(LocalDateTime.now().plusWeeks(1));

        currentUser.getSentInvitations().add(groupInvitation);
        group.getInvitations().add(groupInvitation);
        invitedUser.getReceivedInvitations().add(groupInvitation);

        groupInvitationRepository.save(groupInvitation);
    }

    @Override
    public List<GroupInvitationReadResponse> findMySentInvites() {
        UserProfile currentUser = currentUserService.getCurrentUser();

        return currentUser.getSentInvitations().stream()
                .filter(groupInvitation -> groupInvitation.getStatus().equals(InvitationStatus.PENDING))
                .map(groupInvitationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupInvitationReadResponse> findMyReceivedInvites() {
        UserProfile currentUser = currentUserService.getCurrentUser();

        return currentUser.getReceivedInvitations().stream()
                .filter(groupInvitation -> groupInvitation.getStatus().equals(InvitationStatus.PENDING))
                .map(groupInvitationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void approveInvite(UUID groupId) {
        GroupInvitation groupInvitation = changeStatus(groupId, InvitationStatus.APPROVED);

        GroupMember groupMember = new GroupMember();
        groupMember.setGroup(groupInvitation.getGroup());
        groupMember.setUserProfile(groupInvitation.getInvitedUser());
        groupMember.setRole(GroupRole.PLAYER);
        groupMember.setJoinedAt(LocalDateTime.now());

        groupMemberRepository.save(groupMember);
        groupInvitation.getGroup().getMembers().add(groupMember);
        groupInvitation.getInvitedUser().getGroupMemberships().add(groupMember);
        groupInvitationRepository.save(groupInvitation);
    }

    @Override
    public void declineInvite(UUID groupId) {
        GroupInvitation groupInvitation = changeStatus(groupId, InvitationStatus.DECLINED);
        groupInvitationRepository.save(groupInvitation);
    }

    public GroupInvitation changeStatus(UUID groupId, InvitationStatus status) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new RuntimeException("Group not found"));

        for (GroupInvitation groupInvitation : group.getInvitations()) {
            if (groupInvitation.getExpiresAt().isBefore(LocalDateTime.now())) {
                if (groupInvitation.getInvitedUser().getId().equals(currentUser.getId())) {
                    groupInvitation.setStatus(status);
                    groupInvitation.setRespondedAt(LocalDateTime.now());
                    return groupInvitation;
                }
            }
        }
        throw new RuntimeException("You don't have permission to do that");
    }
}
