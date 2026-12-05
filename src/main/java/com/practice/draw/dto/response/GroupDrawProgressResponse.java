package com.practice.draw.dto.response;

public record GroupDrawProgressResponse(
        int totalParticipants,
        int purchasedGifts,
        int receivedGifts,
        int notPurchasedGifts,
        double progressPercentage
) {}