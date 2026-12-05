package com.practice.wishlist.repository;

import com.practice.wishlist.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WishlistItemRepository extends JpaRepository<WishlistItem, UUID> {

    List<WishlistItem> findAllByWishlist_Id(UUID wishlistId);

    Optional<WishlistItem> findByIdAndWishlist_Id(
            UUID itemId,
            UUID wishlistId
    );

    boolean existsByIdAndWishlist_User_Id(
            UUID itemId,
            UUID userId
    );
}