package com.practice.wishlist.service;

import com.practice.wishlist.dto.request.WishlistCreateRequest;
import com.practice.wishlist.dto.response.WishlistReadResponse;

import java.util.UUID;

public interface WishlistService {

    void createWishlist(WishlistCreateRequest request);

    WishlistReadResponse findWishlist(UUID wishlistId);

    void deleteWishlist(UUID wishlistId);
}
