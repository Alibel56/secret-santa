package com.practice.wishlist.dto.response;

import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record WishlistReadResponse(
        UUID id,
        UUID groupId,
        List<WishlistItemReadResponse> items
) {}
