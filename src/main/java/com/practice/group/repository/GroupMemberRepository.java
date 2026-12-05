package com.practice.group.repository;

import com.practice.group.entity.GroupMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface GroupMemberRepository extends JpaRepository<GroupMember, UUID> {
    boolean existsByGroup_IdAndUserProfile_Id(UUID groupId, UUID userId);
}
