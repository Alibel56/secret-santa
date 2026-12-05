package com.practice.wishlist.controller;

import com.practice.wishlist.dto.request.WishlistItemRequest;
import com.practice.wishlist.dto.response.WishlistItemReadResponse;
import com.practice.wishlist.service.WishlistItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
public class WishlistItemController {

    private final WishlistItemService wishlistItemService;

    @PostMapping("/{wishlistId}/items")
    public ResponseEntity<WishlistItemReadResponse> addItem(
            @PathVariable UUID wishlistId,
            @Valid @RequestBody WishlistItemRequest request
    ) {
        return ResponseEntity.ok(
                wishlistItemService.addItem(
                        wishlistId,
                        request
                )
        );
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<WishlistItemReadResponse> updateItem(
            @PathVariable UUID itemId,
            @Valid @RequestBody WishlistItemRequest request
    ) {
        return ResponseEntity.ok(
                wishlistItemService.updateItem(
                        itemId,
                        request
                )
        );
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<Void> deleteItem(
            @PathVariable UUID itemId
    ) {
        wishlistItemService.deleteItem(itemId);

        return ResponseEntity.noContent().build();
    }
}