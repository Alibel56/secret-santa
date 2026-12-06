package com.practice.chat.controller;

import com.practice.chat.dto.request.ChatMessageCreateRequest;
import com.practice.chat.dto.response.ChatConversationReadResponse;
import com.practice.chat.dto.response.ChatMessageReadResponse;
import com.practice.chat.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @GetMapping
    public Page<ChatConversationReadResponse> findConversations(
            @PageableDefault(size = 30) Pageable pageable
    ) {
        return chatService.findConversations(pageable);
    }

    @GetMapping("/{drawAssignmentId}")
    public ChatConversationReadResponse findConversation(
            @PathVariable UUID drawAssignmentId
    ) {
        return chatService.findConversation(drawAssignmentId);
    }

    @GetMapping("/{conversationId}/messages")
    public Page<ChatMessageReadResponse> findMessages(
            @PathVariable UUID conversationId,
            @PageableDefault(size = 30) Pageable pageable
    ) {
        return chatService.findMessages(conversationId, pageable);
    }

    @PostMapping("/{conversationId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatMessageReadResponse sendMessage(
            @PathVariable UUID conversationId,
            @Valid @RequestBody ChatMessageCreateRequest request
    ) {
        return chatService.sendMessage(conversationId, request);
    }
}
