
package com.practice.chat.service.impl;

import com.practice.chat.dto.request.ChatMessageCreateRequest;
import com.practice.chat.dto.response.ChatConversationReadResponse;
import com.practice.chat.dto.response.ChatMessageReadResponse;
import com.practice.chat.entity.ChatConversation;
import com.practice.chat.entity.ChatMessage;
import com.practice.chat.mapper.ChatMapper;
import com.practice.chat.repository.ChatConversationRepository;
import com.practice.chat.repository.ChatMessageRepository;
import com.practice.chat.service.ChatService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.user.entity.UserProfile;
import com.practice.auth.service.impl.CurrentUserService;
import com.practice.notification.service.NotificationQueue;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChatServiceImpl implements ChatService {

    private final ChatConversationRepository chatConversationRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatMapper chatMapper;
    private final CurrentUserService currentUserService;
    private final NotificationQueue notificationQueue;

    @Override
    public Page<ChatConversationReadResponse> findConversations(Pageable pageable) {
        UUID userId = currentUserService.getCurrentUser().getId();
        return chatConversationRepository.findForParticipant(userId, pageable)
                .map(chatMapper::toConversationResponse);
    }

    @Override
    public ChatConversationReadResponse findConversation(UUID drawAssignmentId) {

        ChatConversation conversation = chatConversationRepository
                .findByDrawAssignment_Id(drawAssignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat conversation not found"
                ));

        UserProfile currentUser = currentUserService.getCurrentUser();

        checkAccess(conversation, currentUser);

        return chatMapper.toConversationResponse(conversation);
    }

    @Override
    public Page<ChatMessageReadResponse> findMessages(
            UUID conversationId,
            Pageable pageable
    ) {

        ChatConversation conversation = findConversationById(conversationId);

        UserProfile currentUser = currentUserService.getCurrentUser();

        checkAccess(conversation, currentUser);

        return chatMessageRepository
                .findAllByConversation_IdOrderByCreatedAtDescIdDesc(
                        conversationId,
                        pageable
                )
                .map(message -> chatMapper.toMessageResponse(message, currentUser.getId().equals(message.getSender().getId())));
    }

    @Override
    @Transactional
    public ChatMessageReadResponse sendMessage(
            UUID conversationId,
            ChatMessageCreateRequest request
    ) {

        ChatConversation conversation = findConversationById(conversationId);

        UserProfile currentUser = currentUserService.getCurrentUser();

        checkAccess(conversation, currentUser);

        ChatMessage message = ChatMessage.builder()
                .sender(currentUser)
                .content(request.getContent().trim())
                .build();

        conversation.addMessage(message);
        ChatMessage savedMessage = chatMessageRepository.save(message);

        var assignment = conversation.getDrawAssignment();
        UserProfile recipient = assignment.getGiver().getId().equals(currentUser.getId())
                ? assignment.getReceiver()
                : assignment.getGiver();
        notificationQueue.enqueueChatMessage(assignment.getDraw().getGroup(), recipient, savedMessage.getId());

        return chatMapper.toMessageResponse(savedMessage, true);
    }

    private ChatConversation findConversationById(UUID conversationId) {

        return chatConversationRepository.findById(conversationId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Chat conversation not found"
                ));
    }

    private void checkAccess(
            ChatConversation conversation,
            UserProfile currentUser
    ) {

        UserProfile giver = conversation.getDrawAssignment().getGiver();
        UserProfile receiver = conversation.getDrawAssignment().getReceiver();

        boolean isParticipant =
                Objects.equals(giver.getId(), currentUser.getId())
                        || Objects.equals(receiver.getId(), currentUser.getId());

        if (!isParticipant) {
            throw new AccessDeniedException(
                    "You are not allowed to access this conversation"
            );
        }
    }
}
