package com.practice.draw.dto.response;

import com.practice.draw.entity.GiftStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record GiftStatusResponse(
        UUID assignmentId,
        GiftStatus status,
        LocalDateTime purchasedAt,
        LocalDateTime receivedAt
) {}