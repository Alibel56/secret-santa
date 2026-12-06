package com.practice.wishlist.controller;

import com.practice.wishlist.dto.request.UnwantedObjectCreateRequest;
import com.practice.wishlist.dto.request.UnwantedObjectUpdateRequest;
import com.practice.wishlist.dto.response.UnwantedObjectReadResponse;
import com.practice.wishlist.service.UnwantedObjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/unwanted-objects")
@RequiredArgsConstructor
public class UnwantedObjectController {

    private final UnwantedObjectService unwantedObjectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnwantedObjectReadResponse create(
            @Valid @RequestBody UnwantedObjectCreateRequest request
    ) {
        return unwantedObjectService.create(request);
    }

    @GetMapping
    public List<UnwantedObjectReadResponse> findAll() {
        return unwantedObjectService.findAll();
    }

    @GetMapping("/{id}")
    public UnwantedObjectReadResponse findById(
            @PathVariable UUID id
    ) {
        return unwantedObjectService.findById(id);
    }

    @PatchMapping("/{id}")
    public UnwantedObjectReadResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UnwantedObjectUpdateRequest request
    ) {
        return unwantedObjectService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID id
    ) {
        unwantedObjectService.delete(id);
    }
}
