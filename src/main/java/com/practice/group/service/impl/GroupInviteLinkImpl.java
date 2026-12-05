package com.practice.group.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.group.dto.response.GroupInviteLinkReadResponse;
import com.practice.group.entity.Group;
import com.practice.group.entity.GroupInviteLink;
import com.practice.group.entity.GroupMember;
import com.practice.group.entity.GroupRole;
import com.practice.group.mapper.GroupInviteLinkMapper;
import com.practice.group.repository.GroupInviteLinkRepository;
import com.practice.group.repository.GroupMemberRepository;
import com.practice.group.repository.GroupRepository;
import com.practice.group.service.GroupInviteLinkService;
import com.practice.user.entity.UserProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;


@Service
@RequiredArgsConstructor
@Transactional
public class GroupInviteLinkImpl implements GroupInviteLinkService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final GroupRepository groupRepository;
    private final GroupInviteLinkRepository groupInviteLinkRepository;
    private final GroupInviteLinkMapper groupInviteLinkMapper;
    private final CurrentUserService currentUserService;
    private final GroupMemberRepository groupMemberRepository;

    @Override
    public GroupInviteLinkReadResponse createInviteLink(UUID groupId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can manage invite links");
        }

        GroupInviteLink groupInviteLink = new GroupInviteLink();
        groupInviteLink.setGroup(group);
        groupInviteLink.setCreatedByUser(currentUser);
        groupInviteLink.setToken(generateInviteToken());
        groupInviteLink.setCode(generateInviteCode());
        groupInviteLink.setMaxUses(10);
        groupInviteLink.setExpiresAt(LocalDateTime.now().plusWeeks(1));

        currentUser.getCreatedInviteLinks().add(groupInviteLink);
        group.getInviteLinks().add(groupInviteLink);

        groupInviteLinkRepository.save(groupInviteLink);
        return groupInviteLinkMapper.toResponse(groupInviteLink);
    }

    @Override
    public GroupInviteLinkReadResponse getInviteLink(UUID groupId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("group not found"));

        if (!group.getOwner().getId().equals(currentUser.getId())) {
            throw new org.springframework.security.access.AccessDeniedException("Only group owner can view invite links");
        }
        GroupInviteLink link = groupInviteLinkRepository.findByGroup(group)
                .orElseThrow(() -> new ResourceNotFoundException("Invite link not found"));
        return groupInviteLinkMapper.toResponse(link);
    }

    @Override
    public void joinByInviteLink(Optional<String> token, Optional<Integer> code) {
        UserProfile currentUser = currentUserService.getCurrentUser();
        if (token.isPresent() == code.isPresent()) {
            throw new IllegalArgumentException("Provide exactly one of token or code");
        }
        GroupInviteLink inviteLink;

        if (token.isPresent()) {
            inviteLink = groupInviteLinkRepository
                    .findByToken(token.get())
                    .orElseThrow(() -> new ResourceNotFoundException("Invite link not found"));
        }
        else {
            inviteLink = groupInviteLinkRepository
                    .findByCode(code.get())
                    .orElseThrow(() -> new ResourceNotFoundException("Invite code not found"));
        }


        if (isMember(currentUser, inviteLink)) {
            throw new ResourceNotFoundException("You are already a member");
        }

        if (!inviteLink.isActive()) {
            throw new ResourceNotFoundException("Invite link is inactive");
        }

        if (inviteLink.getExpiresAt() != null &&
                inviteLink.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new ResourceNotFoundException("Invite link expired");
        }

        if (inviteLink.getMaxUses() != null &&
                inviteLink.getUsedCount() >= inviteLink.getMaxUses()) {
            throw new RuntimeException("Invite link usage limit reached");
        }

        GroupMember member = new GroupMember();
        member.setGroup(inviteLink.getGroup());
        member.setUserProfile(currentUser);
        member.setRole(GroupRole.PLAYER);
        member.setJoinedAt(LocalDateTime.now());

        currentUser.getGroupMemberships().add(member);
        inviteLink.getGroup().getMembers().add(member);

        groupMemberRepository.save(member);

        inviteLink.setUsedCount(inviteLink.getUsedCount() + 1);
        groupInviteLinkRepository.save(inviteLink);
    }

    public String generateInviteToken() {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }

    private Integer generateInviteCode() {
        return ThreadLocalRandom.current().nextInt(10000, 100000);
    }

    private boolean isMember(UserProfile currentUser, GroupInviteLink inviteLink){
        for (GroupMember member : inviteLink.getGroup().getMembers()) {
            if (member.getUserProfile().equals(currentUser)) {
                return true;
            }
        }
        return false;
    }
}
