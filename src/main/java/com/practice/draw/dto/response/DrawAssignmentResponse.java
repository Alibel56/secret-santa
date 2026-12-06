package com.practice.draw.dto.response;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class DrawAssignmentResponse {

    private UUID drawId;

    private UUID groupId;

    private UUID assignmentId;

    private UUID receiverId;

    private String receiverFirstName;

    private String receiverLastName;

    private String receiverAvatarUrl;
}