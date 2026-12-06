package com.practice.wishlist.controller;

import com.practice.wishlist.dto.request.WishlistCreateRequest;
import com.practice.wishlist.dto.response.RecipientPreferencesResponse;
import com.practice.wishlist.dto.response.WishlistReadResponse;
import com.practice.wishlist.service.WishlistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @PostMapping
    public ResponseEntity<WishlistReadResponse> createWishlist(
            @Valid @RequestBody WishlistCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(wishlistService.createWishlist(request));
    }

    @GetMapping
    public List<WishlistReadResponse> findMyWishlists() {
        return wishlistService.findMyWishlists();
    }

    @GetMapping("/for-my-assignment/{drawId}")
    public RecipientPreferencesResponse findRecipientPreferences(@PathVariable UUID drawId) {
        return wishlistService.findRecipientPreferences(drawId);
    }

    @GetMapping("/{wishlistId}")
    public ResponseEntity<WishlistReadResponse> findWishlist(
            @PathVariable UUID wishlistId
    ) {
        return ResponseEntity.ok(
                wishlistService.findWishlist(wishlistId)
        );
    }

    @DeleteMapping("/{wishlistId}")
    public ResponseEntity<Void> deleteWishlist(
            @PathVariable UUID wishlistId
    ) {
        wishlistService.deleteWishlist(wishlistId);

        return ResponseEntity.noContent().build();
    }
}