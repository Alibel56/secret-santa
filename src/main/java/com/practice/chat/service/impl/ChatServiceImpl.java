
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
import com.practice.notification.event.NewChatMessageEvent;
import org.springframework.context.ApplicationEventPublisher;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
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
    private final ApplicationEventPublisher eventPublisher;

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
                .findAllByConversation_IdOrderByCreatedAtDesc(
                        conversationId,
                        pageable
                )
                .map(chatMapper::toMessageResponse);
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
                .conversation(conversation)
                .sender(currentUser)
                .content(request.getContent().trim())
                .build();

        ChatMessage savedMessage = chatMessageRepository.save(message);

        conversation.setUpdatedAt(LocalDateTime.now());

        UserProfile recipient = conversation.getDrawAssignment().getGiver().getId().equals(currentUser.getId())
                ? conversation.getDrawAssignment().getReceiver()
                : conversation.getDrawAssignment().getGiver();
        if (recipient.getCredentials() != null && recipient.getCredentials().getEmail() != null) {
            eventPublisher.publishEvent(new NewChatMessageEvent(recipient.getCredentials().getEmail()));
        }

        return chatMapper.toMessageResponse(savedMessage);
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
