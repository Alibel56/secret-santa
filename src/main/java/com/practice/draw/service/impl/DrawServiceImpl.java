
package com.practice.draw.service.impl;

import com.practice.chat.entity.ChatConversation;
import com.practice.chat.repository.ChatConversationRepository;
import com.practice.draw.algorithm.DrawAlgorithm;
import com.practice.draw.dto.request.DrawCreateRequest;
import com.practice.draw.dto.response.DrawAssignmentResponse;
import com.practice.draw.dto.response.DrawReadResponse;
import com.practice.draw.entity.Draw;
import com.practice.draw.entity.DrawAssignment;
import com.practice.draw.entity.DrawStatus;
import com.practice.draw.mapper.DrawMapper;
import com.practice.draw.repository.DrawAssignmentRepository;
import com.practice.draw.repository.DrawRepository;
import com.practice.draw.service.DrawService;
import com.practice.group.entity.Group;
import com.practice.group.repository.GroupRepository;
import com.practice.user.entity.UserProfile;
import com.practice.auth.service.impl.CurrentUserService;
import lombok.RequiredArgsConstructor;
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

        List<DrawAlgorithm.AssignmentPair> pairs =
                drawAlgorithm.generate(participants);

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
