package com.practice.group.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record GroupCreateRequest(
        @NotBlank(message = "Group should has a name")
        @Size(max = 100) String name,

        @NotNull
        @Min(value = 1, message = "Group should have budget")
        Integer budget,

        @NotNull(message = "Group should have a party date")
        LocalDate partyDate
) {}
