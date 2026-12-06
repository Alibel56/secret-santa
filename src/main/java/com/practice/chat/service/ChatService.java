package com.practice.chat.service;

import com.practice.chat.dto.request.ChatMessageCreateRequest;
import com.practice.chat.dto.response.ChatConversationReadResponse;
import com.practice.chat.dto.response.ChatMessageReadResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface ChatService {

    Page<ChatConversationReadResponse> findConversations(Pageable pageable);

    ChatConversationReadResponse findConversation(UUID drawAssignmentId);

    Page<ChatMessageReadResponse> findMessages(
            UUID conversationId,
            Pageable pageable
    );

    ChatMessageReadResponse sendMessage(
            UUID conversationId,
            ChatMessageCreateRequest request
    );
}