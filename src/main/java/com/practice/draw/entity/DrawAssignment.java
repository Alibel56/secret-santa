package com.practice.draw.entity;

import com.practice.chat.entity.ChatConversation;
import com.practice.user.entity.UserProfile;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Entity
@Table(
        name = "draw_assignments",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"draw_id", "giver_id"}
                ),
                @UniqueConstraint(
                        columnNames = {"draw_id", "receiver_id"}
                )
        }
)
public class DrawAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "draw_id", nullable = false)
    private Draw draw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GiftStatus giftStatus = GiftStatus.WAITING;

    private LocalDateTime purchasedAt;

    private LocalDateTime receivedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giver_id", nullable = false)
    private UserProfile giver;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private UserProfile receiver;

    @OneToOne(
            mappedBy = "drawAssignment",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private ChatConversation chatConversation;

    public void setChatConversation(ChatConversation conversation) {
        this.chatConversation = conversation;

        if (conversation != null) {
            conversation.setDrawAssignment(this);
        }
    }
}