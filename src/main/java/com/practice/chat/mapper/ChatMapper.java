package com.practice.chat.mapper;

import com.practice.chat.dto.response.ChatConversationReadResponse;
import com.practice.chat.dto.response.ChatMessageReadResponse;
import com.practice.chat.entity.ChatConversation;
import com.practice.chat.entity.ChatMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChatMapper {

    @Mapping(source = "drawAssignment.id", target = "drawAssignmentId")
    @Mapping(source = "drawAssignment.draw.id", target = "drawId")
    @Mapping(source = "drawAssignment.draw.group.id", target = "groupId")
    @Mapping(source = "drawAssignment.giftStatus", target = "giftStatus")
    ChatConversationReadResponse toConversationResponse(
            ChatConversation conversation
    );

    @Mapping(source = "ownMessage", target = "ownMessage")
    ChatMessageReadResponse toMessageResponse(
            ChatMessage message, boolean ownMessage
    );
}
