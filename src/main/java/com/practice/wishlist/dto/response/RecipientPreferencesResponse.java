package com.practice.wishlist.dto.response;

import java.util.List;

public record RecipientPreferencesResponse(
        List<WishlistItemReadResponse> items,
        List<UnwantedObjectReadResponse> unwanted
) {}
