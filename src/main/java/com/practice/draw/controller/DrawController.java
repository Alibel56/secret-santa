package com.practice.draw.controller;

import com.practice.draw.dto.request.DrawCreateRequest;
import com.practice.draw.dto.response.DrawAssignmentResponse;
import com.practice.draw.dto.response.DrawReadResponse;
import com.practice.draw.dto.response.GiftStatusResponse;
import com.practice.draw.dto.response.GroupDrawProgressResponse;
import com.practice.draw.service.DrawService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/draws")
@RequiredArgsConstructor
public class DrawController {

    private final DrawService drawService;

    @PostMapping
    public ResponseEntity<DrawReadResponse> createDraw(
            @Valid @RequestBody DrawCreateRequest request
    ) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(drawService.createDraw(request));
    }

    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<DrawReadResponse>> findGroupDraws(
            @PathVariable UUID groupId
    ) {
        return ResponseEntity.ok(
                drawService.findGroupDraws(groupId)
        );
    }

    @GetMapping("/{drawId}")
    public ResponseEntity<DrawReadResponse> findDraw(
            @PathVariable UUID drawId
    ) {
        return ResponseEntity.ok(
                drawService.findDraw(drawId)
        );
    }

    @GetMapping("/{drawId}/my-assignment")
    public ResponseEntity<DrawAssignmentResponse> findMyAssignment(
            @PathVariable UUID drawId
    ) {
        return ResponseEntity.ok(
                drawService.findMyAssignment(drawId)
        );
    }

    @DeleteMapping("/{drawId}")
    public ResponseEntity<Void> cancelDraw(
            @PathVariable UUID drawId
    ) {
        drawService.cancelDraw(drawId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/assignments/{assignmentId}/purchased")
    public ResponseEntity<GiftStatusResponse> markGiftPurchased(
            @PathVariable UUID assignmentId
    ) {
        return ResponseEntity.ok(
                drawService.markGiftPurchased(assignmentId)
        );
    }

    @PatchMapping("/assignments/{assignmentId}/received")
    public ResponseEntity<GiftStatusResponse> markGiftReceived(
            @PathVariable UUID assignmentId
    ) {
        return ResponseEntity.ok(
                drawService.markGiftReceived(assignmentId)
        );
    }

    @GetMapping("/{drawId}/progress")
    public ResponseEntity<GroupDrawProgressResponse> getDrawProgress(
            @PathVariable UUID drawId
    ) {
        return ResponseEntity.ok(
                drawService.getDrawProgress(drawId)
        );
    }
}