package com.practice.wishlist.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WishlistItemRequest(

        @NotBlank
        @Size(max = 2048)
        String productUrl

) {}
