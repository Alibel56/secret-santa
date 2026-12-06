package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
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
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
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

        Group group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        UserProfile invitedUser = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can invite users");
        }
        if (group.getOwner().getId().equals(userId)
                || groupMemberRepository.existsByGroup_IdAndUserProfile_Id(groupId, userId)) {
            throw new IllegalArgumentException("User is already a group member");
        }
        boolean pendingExists = group.getInvitations().stream()
                .anyMatch(invitation -> invitation.getInvitedUser().getId().equals(userId)
                        && isPendingAndValid(invitation));
        if (pendingExists) throw new IllegalArgumentException("Pending invitation already exists");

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
                .filter(this::isPendingAndValid)
                .map(groupInvitationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<GroupInvitationReadResponse> findMyReceivedInvites() {
        UserProfile currentUser = currentUserService.getCurrentUser();

        return currentUser.getReceivedInvitations().stream()
                .filter(this::isPendingAndValid)
                .map(groupInvitationMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public void approveInvite(UUID groupId) {
        GroupInvitation groupInvitation = changeStatus(groupId, InvitationStatus.APPROVED);
        if (groupMemberRepository.existsByGroup_IdAndUserProfile_Id(
                groupInvitation.getGroup().getId(), groupInvitation.getInvitedUser().getId())) {
            throw new IllegalStateException("User is already a member of this group");
        }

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

    private boolean isPendingAndValid(GroupInvitation invitation) {
        return invitation.getStatus() == InvitationStatus.PENDING
                && (invitation.getExpiresAt() == null || invitation.getExpiresAt().isAfter(LocalDateTime.now()));
    }

    public GroupInvitation changeStatus(UUID groupId, InvitationStatus status) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findByIdForUpdate(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        for (GroupInvitation groupInvitation : group.getInvitations()) {
            if (groupInvitation.getInvitedUser().getId().equals(currentUser.getId())
                    && isPendingAndValid(groupInvitation)) {
                groupInvitation.setStatus(status);
                groupInvitation.setRespondedAt(LocalDateTime.now());
                return groupInvitation;
            }
        }
        throw new ResourceNotFoundException("You don't have permission to do that");
    }
}
