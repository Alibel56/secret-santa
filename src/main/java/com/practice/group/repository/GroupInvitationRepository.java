package com.practice.group.repository;


import com.practice.group.entity.GroupInvitation;
import com.practice.group.entity.InvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GroupInvitationRepository extends JpaRepository<GroupInvitation, UUID> {
    boolean existsByGroup_IdAndInvitedUser_IdAndStatus(UUID groupId, UUID userId, InvitationStatus status);
}
