package com.practice.wishlist.dto.response;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record WishlistItemReadResponse(
        String title,
        String description,
        String productUrl,
        String imageUrl,
        BigDecimal price,
        String currency
) {}
