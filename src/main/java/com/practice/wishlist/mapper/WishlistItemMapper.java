package com.practice.wishlist.mapper;

import com.practice.wishlist.dto.response.WishlistItemReadResponse;
import com.practice.wishlist.entity.WishlistItem;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface WishlistItemMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    WishlistItemReadResponse toResponse(WishlistItem item);
}
