package com.practice.wishlist.dto.response;

import java.util.UUID;

public record UnwantedObjectReadResponse(
        UUID id,
        String name,
        String comment
) {}
