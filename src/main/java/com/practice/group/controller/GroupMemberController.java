package com.practice.group.controller;

import com.practice.group.dto.response.GroupMemberReadResponse;
import com.practice.group.service.GroupMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups/{groupId}/members")
@RequiredArgsConstructor
public class GroupMemberController {

    private final GroupMemberService groupMemberService;

    @GetMapping
    public List<GroupMemberReadResponse> findGroupMembers(
            @PathVariable UUID groupId
    ) {
        return groupMemberService.findGroupMembers(groupId);
    }

    @DeleteMapping("/{memberId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroupMember(
            @PathVariable UUID groupId,
            @PathVariable UUID memberId
    ) {
        groupMemberService.deleteGroupMember(groupId, memberId);
    }
}