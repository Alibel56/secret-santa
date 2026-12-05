package com.practice.draw.algorithm;

import com.practice.user.entity.UserProfile;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class DrawAlgorithm {

    public List<AssignmentPair> generate(List<UserProfile> participants) {
        return generate(participants, Map.of());
    }

    public List<AssignmentPair> generate(
            List<UserProfile> participants,
            Map<UUID, Set<UUID>> exclusions
    ) {
        validateParticipants(participants);
        Map<UUID, Set<UUID>> forbidden = exclusions == null ? Map.of() : exclusions;
        List<UserProfile> givers = new ArrayList<>(participants);
        Collections.shuffle(givers);

        Map<UUID, UserProfile> receiversByGiver = new HashMap<>();
        Set<UUID> assignedReceivers = new HashSet<>();
        if (!match(0, givers, participants, forbidden, receiversByGiver, assignedReceivers)) {
            throw new IllegalStateException("No valid draw exists with the selected exclusions");
        }

        List<AssignmentPair> result = new ArrayList<>();
        for (UserProfile giver : givers) {
            result.add(new AssignmentPair(giver, receiversByGiver.get(giver.getId())));
        }
        return result;
    }

    private boolean match(
            int index,
            List<UserProfile> givers,
            List<UserProfile> participants,
            Map<UUID, Set<UUID>> exclusions,
            Map<UUID, UserProfile> assignment,
            Set<UUID> usedReceivers
    ) {
        if (index == givers.size()) return true;
        UserProfile giver = givers.get(index);
        List<UserProfile> candidates = new ArrayList<>(participants);
        Collections.shuffle(candidates);
        Set<UUID> forbidden = exclusions.getOrDefault(giver.getId(), Set.of());

        for (UserProfile receiver : candidates) {
            UUID receiverId = receiver.getId();
            if (giver.getId().equals(receiverId) || forbidden.contains(receiverId)
                    || usedReceivers.contains(receiverId)) continue;
            assignment.put(giver.getId(), receiver);
            usedReceivers.add(receiverId);
            if (match(index + 1, givers, participants, exclusions, assignment, usedReceivers)) return true;
            assignment.remove(giver.getId());
            usedReceivers.remove(receiverId);
        }
        return false;
    }

    private void validateParticipants(List<UserProfile> participants) {
        if (participants == null || participants.size() < 2) {
            throw new IllegalArgumentException("At least two participants are required");
        }
        Set<UUID> ids = new HashSet<>();
        for (UserProfile participant : participants) {
            if (participant == null || participant.getId() == null) {
                throw new IllegalArgumentException("Participants must have valid IDs");
            }
            if (!ids.add(participant.getId())) {
                throw new IllegalArgumentException("Duplicate participants are not allowed");
            }
        }
    }

    public record AssignmentPair(UserProfile giver, UserProfile receiver) {}
}
