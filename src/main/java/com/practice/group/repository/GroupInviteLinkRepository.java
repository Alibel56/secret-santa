package com.practice.group.repository;

import com.practice.group.entity.Group;
import com.practice.group.entity.GroupInviteLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupInviteLinkRepository extends JpaRepository<GroupInviteLink, UUID> {
    Optional<GroupInviteLink> findFirstByGroupOrderByCreatedAtDescIdDesc(Group group);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GroupInviteLink> findByToken(String token);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<GroupInviteLink> findByCode(Integer integer);
}
