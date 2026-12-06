package com.practice.group.mapper;

import com.practice.group.dto.request.GroupCreateRequest;
import com.practice.group.dto.request.GroupUpdateRequest;
import com.practice.group.dto.response.GroupReadResponse;
import com.practice.group.entity.Group;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.entity.UserProfile;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface GroupMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "invitations", ignore = true)
    @Mapping(target = "draws", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Group toEntity(GroupCreateRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "owner", source = "owner")
    GroupReadResponse toResponse(Group group);

    @Mapping(target = "birthDate", ignore = true)
    ProfileReadResponse toOwnerSummary(UserProfile owner);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "owner", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "members", ignore = true)
    @Mapping(target = "invitations", ignore = true)
    @Mapping(target = "inviteLinks", ignore = true)
    @Mapping(target = "draws", ignore = true)
    @Mapping(target = "wishlists", ignore = true)
    @Mapping(target = "notificationLogs", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            GroupUpdateRequest request,
            @MappingTarget Group profile
    );
}
