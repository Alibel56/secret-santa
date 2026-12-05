package com.practice.user.mapper;

import com.practice.user.dto.request.CreateUserRequest;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.entity.UserProfile;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "avatar_url", ignore = true)
    @Mapping(target = "birthDate", ignore = true)
    @Mapping(target = "credentials", ignore = true)
    @Mapping(target = "ownedGroups", ignore = true)
    @Mapping(target = "groupMemberships", ignore = true)
    @Mapping(target = "receivedInvitations", ignore = true)
    @Mapping(target = "sentInvitations", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    UserProfile toEntity(CreateUserRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    ProfileReadResponse toResponse(UserProfile userProfile);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntity(
            UpdateProfileRequest request,
            @MappingTarget UserProfile profile
    );

}