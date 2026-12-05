
package com.practice.draw.service.impl;

import com.practice.chat.entity.ChatConversation;
import com.practice.chat.repository.ChatConversationRepository;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.draw.algorithm.DrawAlgorithm;
import com.practice.draw.dto.request.DrawCreateRequest;
import com.practice.draw.dto.response.DrawAssignmentResponse;
import com.practice.draw.dto.response.DrawReadResponse;
import com.practice.draw.dto.response.GiftStatusResponse;
import com.practice.draw.dto.response.GroupDrawProgressResponse;
import com.practice.draw.entity.Draw;
import com.practice.draw.entity.DrawAssignment;
import com.practice.draw.entity.DrawStatus;
import com.practice.draw.entity.GiftStatus;
import com.practice.draw.mapper.DrawMapper;
import com.practice.draw.repository.DrawAssignmentRepository;
import com.practice.draw.repository.DrawRepository;
import com.practice.draw.service.DrawService;
import com.practice.group.entity.Group;
import com.practice.group.repository.GroupRepository;
import com.practice.user.entity.UserProfile;
import com.practice.auth.service.impl.CurrentUserService;
import com.practice.notification.event.DrawCompletedEvent;
import org.springframework.context.ApplicationEventPublisher;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class DrawServiceImpl implements DrawService {

    private final CurrentUserService currentUserService;

    private final GroupRepository groupRepository;
    private final DrawRepository drawRepository;
    private final DrawAssignmentRepository drawAssignmentRepository;

    private final DrawAlgorithm drawAlgorithm;
    private final DrawMapper drawMapper;

    private final ChatConversationRepository chatConversationRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public DrawReadResponse createDraw(DrawCreateRequest request) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        Group group = groupRepository
                .findByIdAndOwner(request.getGroupId(), currentUser)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Group not found or access denied"
                ));

        List<UserProfile> participants = getParticipants(group);

        if (participants.size() < 2) {
            throw new IllegalStateException(
                    "At least two participants are required"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        Draw draw = new Draw();
        draw.setGroup(group);
        draw.setCreator(currentUser);
        draw.setCreatedAt(now);

        Map<UUID, java.util.Set<UUID>> exclusions = new LinkedHashMap<>();
        java.util.Set<UUID> participantIds = participants.stream()
                .map(UserProfile::getId).collect(java.util.stream.Collectors.toSet());
        if (request.getExclusions() != null) {
            for (var exclusion : request.getExclusions()) {
                if (!participantIds.contains(exclusion.getGiverId())
                        || !participantIds.contains(exclusion.getReceiverId())) {
                    throw new IllegalArgumentException("Draw exclusions must reference group participants");
                }
                exclusions.computeIfAbsent(exclusion.getGiverId(), ignored -> new java.util.HashSet<>())
                        .add(exclusion.getReceiverId());
            }
        }
        List<DrawAlgorithm.AssignmentPair> pairs =
                drawAlgorithm.generate(participants, exclusions);

        List<DrawAssignment> assignments = new ArrayList<>();

        for (DrawAlgorithm.AssignmentPair pair : pairs) {

            DrawAssignment assignment = new DrawAssignment();

            assignment.setDraw(draw);
            assignment.setGiver(pair.giver());
            assignment.setReceiver(pair.receiver());

            assignments.add(assignment);
        }

        draw.setAssignments(assignments);
        draw.setStatus(DrawStatus.COMPLETED);
        draw.setCompletedAt(now);

        Draw savedDraw = drawRepository.save(draw);

        List<DrawAssignment> savedAssignments =
                drawAssignmentRepository.saveAll(assignments);

        List<ChatConversation> conversations = savedAssignments.stream()
                .map(assignment -> {
                    ChatConversation conversation = ChatConversation.builder()
                            .drawAssignment(assignment)
                            .build();

                    assignment.setChatConversation(conversation);

                    return conversation;
                })
                .toList();

        chatConversationRepository.saveAll(conversations);

        participants.stream()
                .filter(user -> user.getCredentials() != null && user.getCredentials().getEmail() != null)
                .forEach(user -> eventPublisher.publishEvent(
                        new DrawCompletedEvent(user.getCredentials().getEmail())));

        return drawMapper.toReadResponse(savedDraw);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DrawReadResponse> findGroupDraws(UUID groupId) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        groupRepository.findByIdAndOwner(groupId, currentUser)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Group not found or access denied"
                ));

        return drawRepository
                .findAllByGroup_IdOrderByCreatedAtDesc(groupId)
                .stream()
                .map(drawMapper::toReadResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public DrawReadResponse findDraw(UUID drawId) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        Draw draw = drawRepository
                .findByIdAndGroup_Owner_Id(
                        drawId,
                        currentUser.getId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Draw not found or access denied"
                ));

        return drawMapper.toReadResponse(draw);
    }

    @Override
    @Transactional(readOnly = true)
    public DrawAssignmentResponse findMyAssignment(UUID drawId) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        Draw draw = drawRepository.findById(drawId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Draw not found"
                ));

        boolean participant = draw.getGroup().getOwner().getId().equals(currentUser.getId())
                || draw.getGroup().getMembers().stream()
                .anyMatch(member -> member.getUserProfile().getId().equals(currentUser.getId()));
        if (!participant) {
            throw new AccessDeniedException("You are not a participant of this draw");
        }

        if (draw.getStatus() != DrawStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Draw has not been completed"
            );
        }

        DrawAssignment assignment = drawAssignmentRepository
                .findByDraw_IdAndGiver_Id(
                        drawId,
                        currentUser.getId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Assignment not found for current user"
                ));

        return drawMapper.toAssignmentResponse(assignment);
    }

    @Override
    public void cancelDraw(UUID drawId) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        Draw draw = drawRepository
                .findByIdAndGroup_Owner_Id(
                        drawId,
                        currentUser.getId()
                )
                .orElseThrow(() -> new IllegalArgumentException(
                        "Draw not found or access denied"
                ));

        if (draw.getStatus() == DrawStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Draw is already cancelled"
            );
        }

        draw.getAssignments().clear();

        draw.setStatus(DrawStatus.CANCELLED);

        drawRepository.save(draw);
    }

    @Override
    @Transactional
    public GiftStatusResponse markGiftPurchased(UUID assignmentId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        DrawAssignment assignment = drawAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Draw assignment not found: " + assignmentId
                ));

        if (!assignment.getGiver().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "Only giver can mark gift as purchased"
            );
        }

        if (assignment.getGiftStatus() != GiftStatus.WAITING) {
            throw new IllegalStateException(
                    "Gift cannot be marked as purchased from current status"
            );
        }

        assignment.setGiftStatus(GiftStatus.PURCHASED);
        assignment.setPurchasedAt(LocalDateTime.now());

        return toGiftStatusResponse(assignment);
    }

    @Override
    @Transactional
    public GiftStatusResponse markGiftReceived(UUID assignmentId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        DrawAssignment assignment = drawAssignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Draw assignment not found: " + assignmentId
                ));

        if (!assignment.getReceiver().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "Only receiver can confirm gift receipt"
            );
        }

        if (assignment.getGiftStatus() != GiftStatus.PURCHASED) {
            throw new IllegalStateException(
                    "Gift must be purchased before it can be received"
            );
        }

        assignment.setGiftStatus(GiftStatus.RECEIVED);
        assignment.setReceivedAt(LocalDateTime.now());

        return toGiftStatusResponse(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public GroupDrawProgressResponse getDrawProgress(UUID drawId) {

        UserProfile currentUser = currentUserService.getCurrentUser();

        Draw draw = drawRepository
                .findByIdAndGroup_Owner_Id(drawId, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Draw not found: " + drawId
                ));

        long total = drawAssignmentRepository.countByDraw_Id(draw.getId());

        long waiting = drawAssignmentRepository.countByDraw_IdAndGiftStatus(
                drawId,
                GiftStatus.WAITING
        );

        long purchased = drawAssignmentRepository.countByDraw_IdAndGiftStatus(
                drawId,
                GiftStatus.PURCHASED
        );

        long received = drawAssignmentRepository.countByDraw_IdAndGiftStatus(
                drawId,
                GiftStatus.RECEIVED
        );

        double progress = total == 0
                ? 0.0
                : (purchased + received) * 100.0 / total;

        return new GroupDrawProgressResponse(
                Math.toIntExact(total),
                Math.toIntExact(purchased),
                Math.toIntExact(received),
                Math.toIntExact(waiting),
                Math.round(progress * 100.0) / 100.0
        );
    }


    private GiftStatusResponse toGiftStatusResponse(DrawAssignment assignment) {
        return new GiftStatusResponse(
                assignment.getId(),
                assignment.getGiftStatus(),
                assignment.getPurchasedAt(),
                assignment.getReceivedAt()
        );
    }

    private List<UserProfile> getParticipants(Group group) {

        Map<UUID, UserProfile> participants = new LinkedHashMap<>();

        participants.put(
                group.getOwner().getId(),
                group.getOwner()
        );

        group.getMembers().forEach(member -> {

            UserProfile user = member.getUserProfile();

            participants.put(
                    user.getId(),
                    user
            );
        });

        return new ArrayList<>(participants.values());
    }
}
