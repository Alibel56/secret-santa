package com.practice.group.mapper;

import com.practice.group.dto.response.GroupMemberReadResponse;
import com.practice.group.entity.GroupMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GroupMemberMapper {

    @Mapping(source = "group.name", target = "groupName")
    @Mapping(source = "userProfile.firstName", target = "firstName")
    @Mapping(source = "userProfile.lastName", target = "lastName")
    @Mapping(source = "userProfile.id", target = "userId")
    GroupMemberReadResponse toResponse(GroupMember member);
}
