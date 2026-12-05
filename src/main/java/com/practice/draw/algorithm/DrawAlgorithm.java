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

        List<UserProfile> receivers = new ArrayList<>(participants);
        Collections.shuffle(receivers);
        int size = givers.size();
        int[] giverForReceiver = new int[size];
        int[] receiverForGiver = new int[size];
        Arrays.fill(giverForReceiver, -1);
        Arrays.fill(receiverForGiver, -1);

        for (int giver = 0; giver < size; giver++) {
            if (!assign(giver, givers, receivers, forbidden, giverForReceiver, receiverForGiver)) {
                throw new IllegalStateException("No valid draw exists with the selected exclusions");
            }
        }
        List<AssignmentPair> result = new ArrayList<>(size);
        for (int giver = 0; giver < size; giver++) {
            result.add(new AssignmentPair(givers.get(giver), receivers.get(receiverForGiver[giver])));
        }
        return result;
    }

    // Follow alternating edges until a free receiver can complete the matching.
    private boolean assign(int start, List<UserProfile> givers, List<UserProfile> receivers,
                           Map<UUID, Set<UUID>> exclusions, int[] giverForReceiver, int[] receiverForGiver) {
        int[] parent = new int[receivers.size()];
        Arrays.fill(parent, -1);
        Deque<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            int giver = queue.remove();
            UUID giverId = givers.get(giver).getId();
            Set<UUID> forbidden = exclusions.getOrDefault(giverId, Set.of());
            for (int receiver = 0; receiver < receivers.size(); receiver++) {
                UUID receiverId = receivers.get(receiver).getId();
                if (parent[receiver] >= 0 || receiverId.equals(giverId) || forbidden.contains(receiverId)) {
                    continue;
                }
                parent[receiver] = giver;
                if (giverForReceiver[receiver] >= 0) {
                    queue.add(giverForReceiver[receiver]);
                    continue;
                }
                int next = receiver;
                while (next >= 0) {
                    int owner = parent[next];
                    int previous = receiverForGiver[owner];
                    receiverForGiver[owner] = next;
                    giverForReceiver[next] = owner;
                    next = previous;
                }
                return true;
            }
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
