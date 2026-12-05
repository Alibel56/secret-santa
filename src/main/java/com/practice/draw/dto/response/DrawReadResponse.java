package com.practice.draw.dto.response;

import com.practice.draw.entity.DrawStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class DrawReadResponse {

    private UUID id;

    private UUID groupId;

    private String groupName;

    private UUID creatorId;

    private String creatorName;

    private DrawStatus status;

    private Integer participantsCount;

    private LocalDateTime createdAt;

    private LocalDateTime completedAt;
}