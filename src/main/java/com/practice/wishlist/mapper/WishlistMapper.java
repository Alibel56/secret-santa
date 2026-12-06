package com.practice.wishlist.mapper;

import com.practice.wishlist.dto.response.WishlistReadResponse;
import com.practice.wishlist.entity.Wishlist;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
        componentModel = "spring",
        uses = WishlistItemMapper.class
)
public interface WishlistMapper {

    @Mapping(source = "group.id", target = "groupId")
    WishlistReadResponse toResponse(Wishlist wishlist);
}
