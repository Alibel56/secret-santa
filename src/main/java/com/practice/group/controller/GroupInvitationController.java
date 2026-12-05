package com.practice.group.controller;

import com.practice.group.dto.response.GroupInvitationReadResponse;
import com.practice.group.service.GroupInvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupId}/invitations")
@RequiredArgsConstructor
public class GroupInvitationController {

    private final GroupInvitationService groupInvitationService;

    @PostMapping("/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public void inviteGroupMember(
            @PathVariable UUID groupId,
            @PathVariable UUID userId
    ) {
        groupInvitationService.inviteGroupMember(groupId, userId);
    }

    @GetMapping("/sent")
    public List<GroupInvitationReadResponse> findMySentInvites() {
        return groupInvitationService.findMySentInvites();
    }

    @GetMapping("/received")
    public List<GroupInvitationReadResponse> findMyReceivedInvites() {
        return groupInvitationService.findMyReceivedInvites();
    }

    @PostMapping("/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approveInvite(
            @PathVariable UUID groupId
    ) {
        groupInvitationService.approveInvite(groupId);
    }

    @PostMapping("/decline")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void declineInvite(
            @PathVariable UUID groupId
    ) {
        groupInvitationService.declineInvite(groupId);
    }
}