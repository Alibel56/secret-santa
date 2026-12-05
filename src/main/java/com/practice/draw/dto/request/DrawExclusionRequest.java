package com.practice.draw.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.UUID;

@Data
public class DrawExclusionRequest {
    @NotNull
    private UUID giverId;
    @NotNull
    private UUID receiverId;
}
