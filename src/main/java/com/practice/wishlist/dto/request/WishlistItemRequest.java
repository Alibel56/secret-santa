package com.practice.wishlist.dto.request;

import jakarta.validation.constraints.NotBlank;

public record WishlistItemRequest(

        @NotBlank
        String productUrl

) {}
