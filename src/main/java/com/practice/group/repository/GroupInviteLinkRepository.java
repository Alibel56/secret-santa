package com.practice.group.repository;

import com.practice.group.entity.Group;
import com.practice.group.entity.GroupInviteLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupInviteLinkRepository extends JpaRepository<GroupInviteLink, UUID> {
    Optional<GroupInviteLink> findByGroup(Group group);
    Optional<GroupInviteLink> findByToken(String token);
    Optional<GroupInviteLink> findByCode(Integer integer);
}
