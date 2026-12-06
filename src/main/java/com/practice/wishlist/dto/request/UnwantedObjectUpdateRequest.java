package com.practice.wishlist.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

public record UnwantedObjectUpdateRequest(
        @Size(max = 255)
        String name,

        @Size(max = 1000)
        String comment
) {}
