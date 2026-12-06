package com.practice.group.mapper;

import com.practice.group.dto.response.GroupInvitationReadResponse;
import com.practice.group.entity.GroupInvitation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupInvitationMapper {

    @Mapping(source = "group.id", target = "groupId")
    @Mapping(source = "group.name", target = "groupName")
    GroupInvitationReadResponse toResponse(GroupInvitation invitation);
}
