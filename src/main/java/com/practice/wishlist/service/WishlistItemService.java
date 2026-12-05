package com.practice.wishlist.service;

import com.practice.wishlist.dto.request.WishlistItemRequest;
import com.practice.wishlist.dto.response.WishlistItemReadResponse;

import java.util.List;
import java.util.UUID;

public interface WishlistItemService {

    WishlistItemReadResponse addItem(UUID wishListId, WishlistItemRequest request);

    WishlistItemReadResponse updateItem(UUID id, WishlistItemRequest request);

    void deleteItem(UUID id);
}
