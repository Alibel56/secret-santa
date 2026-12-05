package com.practice.wishlist.mapper;

import com.practice.wishlist.dto.request.UnwantedObjectCreateRequest;
import com.practice.wishlist.dto.request.UnwantedObjectUpdateRequest;
import com.practice.wishlist.dto.response.UnwantedObjectReadResponse;
import com.practice.wishlist.entity.UnwantedObject;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UnwantedObjectMapper {

    UnwantedObjectReadResponse toResponse(UnwantedObject unwantedObject);

    List<UnwantedObjectReadResponse> toResponseList(
            List<UnwantedObject> unwantedObjects
    );

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    UnwantedObject toEntity(UnwantedObjectCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void update(
            UnwantedObjectUpdateRequest request,
            @MappingTarget UnwantedObject unwantedObject
    );
}
