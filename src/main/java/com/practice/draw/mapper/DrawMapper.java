package com.practice.draw.mapper;

import com.practice.draw.dto.response.DrawAssignmentResponse;
import com.practice.draw.dto.response.DrawReadResponse;
import com.practice.draw.entity.Draw;
import com.practice.draw.entity.DrawAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DrawMapper {

    @Mapping(target = "groupId", source = "group.id")
    @Mapping(target = "groupName", source = "group.name")
    @Mapping(target = "creatorId", source = "creator.id")
    @Mapping(
            target = "creatorName",
            expression = "java(draw.getCreator().getFirstName() + \" \" + draw.getCreator().getLastName())"
    )
    @Mapping(target = "participantsCount", expression = "java(draw.getAssignments().size())")
    DrawReadResponse toReadResponse(Draw draw);

    @Mapping(target = "drawId", source = "draw.id")
    @Mapping(target = "groupId", source = "draw.group.id")
    @Mapping(target = "assignmentId", source = "id")
    @Mapping(target = "receiverId", source = "receiver.id")
    @Mapping(target = "receiverFirstName", source = "receiver.firstName")
    @Mapping(target = "receiverLastName", source = "receiver.lastName")
    @Mapping(target = "receiverAvatarUrl", source = "receiver.avatar_url")
    DrawAssignmentResponse toAssignmentResponse(DrawAssignment assignment);
}