package com.practice.user.mapper;

import com.practice.user.dto.request.CreateUserRequest;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.entity.UserProfile;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    @Mapping(target = "avatar_url", ignore = true)
    @Mapping(target = "birthDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    UserProfile toEntity(CreateUserRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ProfileReadResponse toResponse(UserProfile userProfile);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(
            UpdateProfileRequest request,
            @MappingTarget UserProfile profile
    );

}