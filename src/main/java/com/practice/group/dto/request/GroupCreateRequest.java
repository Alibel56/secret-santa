package com.practice.group.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record GroupCreateRequest(
        @NotBlank(message = "Group should has a name")
        String name,

        @Min(value = 1, message = "Group should have budget")
        Integer budget,

        @NotNull(message = "Group should have a party date")
        LocalDate partyDate
) {}
