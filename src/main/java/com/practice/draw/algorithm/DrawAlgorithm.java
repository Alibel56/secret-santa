
package com.practice.draw.algorithm;

import com.practice.user.entity.UserProfile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class DrawAlgorithm {

    public List<AssignmentPair> generate(List<UserProfile> participants) {

        if (participants == null || participants.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two participants are required"
            );
        }

        Set<Object> participantIds = new HashSet<>();

        for (UserProfile participant : participants) {
            if (participant == null || participant.getId() == null) {
                throw new IllegalArgumentException(
                        "Participants must have valid IDs"
                );
            }

            if (!participantIds.add(participant.getId())) {
                throw new IllegalArgumentException(
                        "Duplicate participants are not allowed"
                );
            }
        }

        List<UserProfile> shuffled = new ArrayList<>(participants);

        Collections.shuffle(shuffled);

        int offset = ThreadLocalRandom.current()
                .nextInt(1, shuffled.size());

        List<AssignmentPair> assignments = new ArrayList<>();

        for (int i = 0; i < shuffled.size(); i++) {

            UserProfile giver = shuffled.get(i);

            UserProfile receiver = shuffled.get(
                    (i + offset) % shuffled.size()
            );

            assignments.add(new AssignmentPair(giver, receiver));
        }

        return assignments;
    }

    public record AssignmentPair(
            UserProfile giver,
            UserProfile receiver
    ) {}
}
