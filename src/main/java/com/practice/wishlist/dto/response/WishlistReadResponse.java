package com.practice.wishlist.dto.response;

import lombok.Builder;

import java.util.List;

@Builder
public record WishlistReadResponse(
        List<WishlistItemReadResponse> items
) {}
