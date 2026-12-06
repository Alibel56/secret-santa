package com.practice.chat.dto.response;

import com.practice.draw.entity.GiftStatus;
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

    private UUID groupId;

    private GiftStatus giftStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}