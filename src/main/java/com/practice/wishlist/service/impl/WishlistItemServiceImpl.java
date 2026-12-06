package com.practice.wishlist.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.user.entity.UserProfile;
import com.practice.wishlist.dto.request.ProductMetadata;
import com.practice.wishlist.dto.request.WishlistItemRequest;
import com.practice.wishlist.dto.response.WishlistItemReadResponse;
import com.practice.wishlist.entity.Wishlist;
import com.practice.wishlist.entity.WishlistItem;
import com.practice.wishlist.mapper.WishlistItemMapper;
import com.practice.wishlist.repository.WishlistItemRepository;
import com.practice.wishlist.service.WishlistItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistItemServiceImpl implements WishlistItemService {

    private final WishlistItemRepository wishlistItemRepository;
    private final WishlistItemMapper wishlistItemMapper;
    private final CurrentUserService currentUserService;
    private final ProductMetadataServiceImpl productMetadataService;


    @Override
    public WishlistItemReadResponse addItem(UUID wishListId, WishlistItemRequest request) {
        UserProfile userProfile = currentUserService.getCurrentUser();

        for (Wishlist wishlist :userProfile.getWishlists()){
            if(wishlist.getId().equals(wishListId)){
                ProductMetadata metadata = productMetadataService.fetchProduct(request.productUrl());
                WishlistItem wishlistItem = new WishlistItem();
                wishlistItem.setWishlist(wishlist);
                wishlistItem.setTitle(metadata.title());
                wishlistItem.setDescription(metadata.description());
                wishlistItem.setProductUrl(request.productUrl());
                wishlistItem.setImageUrl(metadata.imageUrl());
                wishlistItem.setPrice(metadata.price());
                wishlistItem.setCurrency(metadata.currency());

                wishlist.getItems().add(wishlistItem);
                wishlistItemRepository.save(wishlistItem);

                return wishlistItemMapper.toResponse(wishlistItem);
            }
        }

        throw new ResourceNotFoundException("Wishlist not found");
    }

    @Override
    public WishlistItemReadResponse updateItem(UUID id, WishlistItemRequest request) {
        UserProfile userProfile = currentUserService.getCurrentUser();
        for (Wishlist wishlist: userProfile.getWishlists()){
            for(WishlistItem item: wishlist.getItems()){
                if(item.getId().equals(id)){
                    ProductMetadata metadata = productMetadataService.fetchProduct(request.productUrl());

                    item.setTitle(metadata.title());
                    item.setDescription(metadata.description());
                    item.setProductUrl(request.productUrl());
                    item.setImageUrl(metadata.imageUrl());
                    item.setPrice(metadata.price());
                    item.setCurrency(metadata.currency());

                    wishlistItemRepository.save(item);

                    return wishlistItemMapper.toResponse(item);
                }
            }
        }
        throw new ResourceNotFoundException("item not found");
    }

    @Override
    public void deleteItem(UUID id) {
        UserProfile userProfile = currentUserService.getCurrentUser();
        WishlistItem item = userProfile.getWishlists().stream()
                .flatMap(wishlist -> wishlist.getItems().stream())
                .filter(candidate -> candidate.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist item not found"));
        item.getWishlist().getItems().removeIf(candidate -> id.equals(candidate.getId()));
        item.setWishlist(null);
    }
}
