package com.practice.wishlist.dto.request;

import com.practice.wishlist.entity.Marketplace;

import java.math.BigDecimal;

public record ProductMetadata(
        String title,
        String description,
        String imageUrl,
        BigDecimal price,
        String currency,
        Marketplace marketplace
) {}
