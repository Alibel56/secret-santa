package com.practice.wishlist.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UnwantedObjectCreateRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @JsonAlias("comments")
        @Size(max = 1000)
        String comment
) {}
