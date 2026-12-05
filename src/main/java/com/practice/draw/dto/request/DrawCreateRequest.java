package com.practice.draw.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
public class DrawCreateRequest {

    @NotNull
    private UUID groupId;

    private List<@NotNull @Valid DrawExclusionRequest> exclusions = new ArrayList<>();
}