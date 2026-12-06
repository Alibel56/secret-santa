package com.practice.group.repository;

import com.practice.group.entity.Group;
import com.practice.user.entity.UserProfile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface GroupRepository extends JpaRepository<Group, UUID> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select g from Group g where g.id = :groupId")
    Optional<Group> findByIdForUpdate(@Param("groupId") UUID groupId);

    List<Group> findAllByOwner(UserProfile owner);

    @Query("select distinct g from Group g left join g.members m where g.owner = :user or m.userProfile = :user")
    List<Group> findAllVisibleToUser(@Param("user") UserProfile user);
    Optional<Group> findByIdAndOwner(UUID groupId, UserProfile owner);
    @Query("select g.id from Group g where g.partyDate = :partyDate")
    List<UUID> findIdsByPartyDate(@Param("partyDate") LocalDate partyDate);
}
