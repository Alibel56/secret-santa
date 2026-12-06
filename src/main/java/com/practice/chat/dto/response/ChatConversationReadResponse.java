package com.practice.chat.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ChatConversationReadResponse {

    private UUID id;

    private UUID drawAssignmentId;

    private UUID drawId;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}