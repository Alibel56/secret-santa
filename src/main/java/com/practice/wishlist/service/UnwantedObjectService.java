package com.practice.wishlist.service;

import com.practice.wishlist.dto.request.UnwantedObjectCreateRequest;
import com.practice.wishlist.dto.request.UnwantedObjectUpdateRequest;
import com.practice.wishlist.dto.response.UnwantedObjectReadResponse;

import java.util.List;
import java.util.UUID;

public interface UnwantedObjectService {

    UnwantedObjectReadResponse create(UnwantedObjectCreateRequest request);

    List<UnwantedObjectReadResponse> findAll();

    UnwantedObjectReadResponse findById(UUID id);

    UnwantedObjectReadResponse update(
            UUID id,
            UnwantedObjectUpdateRequest request
    );

    void delete(UUID id);
}
