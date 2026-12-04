package com.practice.group.controller;

import com.practice.group.dto.request.GroupCreateRequest;
import com.practice.group.dto.request.GroupUpdateRequest;
import com.practice.group.dto.response.GroupReadResponse;
import com.practice.group.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
public class GroupController {

    private final GroupService groupService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createGroup(
            @Valid @RequestBody GroupCreateRequest request
    ) {
        groupService.createGroup(request);
    }

    @DeleteMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGroup(
            @PathVariable UUID groupId
    ) {
        groupService.deleteGroup(groupId);
    }

    @PutMapping("/{groupId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateGroup(
            @PathVariable UUID groupId,
            @Valid @RequestBody GroupUpdateRequest request
    ) {
        groupService.updateGroup(groupId, request);
    }

    @GetMapping("/my")
    public List<GroupReadResponse> findMyGroups() {
        return groupService.findMyGroups();
    }
}