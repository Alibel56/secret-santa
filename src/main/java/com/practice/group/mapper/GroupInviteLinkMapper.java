package com.practice.group.mapper;

import com.practice.group.dto.response.GroupInviteLinkReadResponse;
import com.practice.group.entity.GroupInviteLink;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface GroupInviteLinkMapper {

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    GroupInviteLinkReadResponse toResponse(GroupInviteLink link);
}
