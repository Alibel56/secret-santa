package com.practice.wishlist.dto.response;

import lombok.Builder;

import java.math.BigDecimal;
import java.util.UUID;

@Builder
public record WishlistItemReadResponse(
        UUID id,
        String title,
        String description,
        String productUrl,
        String imageUrl,
        BigDecimal price,
        String currency
) {}
