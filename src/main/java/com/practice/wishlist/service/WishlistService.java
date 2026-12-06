package com.practice.wishlist.service;

import com.practice.wishlist.dto.request.WishlistCreateRequest;
import com.practice.wishlist.dto.response.WishlistReadResponse;

import java.util.List;
import java.util.UUID;

public interface WishlistService {

    WishlistReadResponse createWishlist(WishlistCreateRequest request);

    List<WishlistReadResponse> findMyWishlists();
    WishlistReadResponse findWishlist(UUID wishlistId);

    void deleteWishlist(UUID wishlistId);
}
