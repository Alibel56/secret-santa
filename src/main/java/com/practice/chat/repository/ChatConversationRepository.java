package com.practice.chat.repository;

import com.practice.chat.entity.ChatConversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ChatConversationRepository extends JpaRepository<ChatConversation, UUID> {

    @Query("""
            select c from ChatConversation c join c.drawAssignment a
            where a.giver.id = :userId or a.receiver.id = :userId
            order by coalesce(c.updatedAt, c.createdAt) desc, c.id desc
            """)
    Page<ChatConversation> findForParticipant(@Param("userId") UUID userId, Pageable pageable);

    Optional<ChatConversation> findByDrawAssignment_Id(UUID drawAssignmentId);

}