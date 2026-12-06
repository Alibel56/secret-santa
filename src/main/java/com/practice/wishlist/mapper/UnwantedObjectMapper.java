package com.practice.wishlist.mapper;

import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.entity.UserProfile;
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

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(
            UnwantedObjectUpdateRequest request,
            @MappingTarget UnwantedObject object
    );
}
