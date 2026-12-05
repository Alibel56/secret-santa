package com.practice.draw.repository;

import com.practice.draw.entity.DrawAssignment;
import com.practice.draw.entity.GiftStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DrawAssignmentRepository extends JpaRepository<DrawAssignment, UUID> {

    Optional<DrawAssignment> findByDraw_IdAndGiver_Id(
            UUID drawId,
            UUID giverId
    );

    long countByDraw_Id(UUID drawId);

    long countByDraw_IdAndGiftStatus(UUID drawId, GiftStatus giftStatus);
}