package com.practice.wishlist.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record WishlistCreateRequest(

        @NotNull
        UUID groupId

) {}