package com.practice.group.repository;

import com.practice.group.entity.Group;
import com.practice.user.entity.UserProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupRepository extends JpaRepository<Group, UUID> {
    List<Group> findAllByOwner(UserProfile owner);
    Optional<Group> findByIdAndOwner(UUID groupId, UserProfile owner);
    List<Group> findByPartyDate(LocalDate tomorrow);
}
