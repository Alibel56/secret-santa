package com.practice.wishlist.mapper;

import com.practice.wishlist.dto.response.WishlistReadResponse;
import com.practice.wishlist.entity.Wishlist;
import org.mapstruct.Mapper;

@Mapper(
        componentModel = "spring",
        uses = WishlistItemMapper.class
)
public interface WishlistMapper {

    WishlistReadResponse toResponse(Wishlist wishlist);
}
