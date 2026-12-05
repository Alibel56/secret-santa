package com.practice.group.controller;

import com.practice.group.dto.response.GroupInviteLinkReadResponse;
import com.practice.group.service.GroupInviteLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupId}/invite-link")
@RequiredArgsConstructor
public class GroupInviteLinkController {

    private final GroupInviteLinkService groupInviteLinkService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GroupInviteLinkReadResponse createInviteLink(
            @PathVariable UUID groupId
    ) {
        return groupInviteLinkService.createInviteLink(groupId);
    }

    @GetMapping
    public GroupInviteLinkReadResponse getInviteLink(
            @PathVariable UUID groupId
    ) {
        return groupInviteLinkService.getInviteLink(groupId);
    }

    @PostMapping("/join/token")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void joinByInviteLink(
            @RequestParam String token
    ) {
        groupInviteLinkService.joinByInviteLink(Optional.of(token), Optional.empty());
    }

    @PostMapping("/join/code")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void joinByInviteСode(
            @RequestParam Integer code
    ) {
        groupInviteLinkService.joinByInviteLink(Optional.empty(), Optional.of(code));
    }

}