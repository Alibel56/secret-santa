package com.practice.group.entity;

import com.practice.draw.entity.Draw;
import com.practice.notification.entity.NotificationLog;
import com.practice.user.entity.UserProfile;
import com.practice.wishlist.entity.Wishlist;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Table(name = "\"group\"")
public class Group{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Integer budget;

    @Column(nullable = false)
    private LocalDate partyDate;

    // владелец группы
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private UserProfile owner;

    // члены группы
    @OneToMany(
            mappedBy = "group",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<GroupMember> members = new ArrayList<>();

    // приглашения в группу
    @OneToMany(
            mappedBy = "group",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<GroupInvitation> invitations = new ArrayList<>();

    // пригласительные ссылки
    @OneToMany(
            mappedBy = "group",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<GroupInviteLink> inviteLinks = new ArrayList<>();

    // жеребьевки
    @OneToMany(mappedBy = "group", cascade = CascadeType.REMOVE)
    private List<Draw> draws = new ArrayList<>();

    // списки желаний
    @OneToMany(mappedBy = "group", cascade = CascadeType.REMOVE)
    private List<Wishlist> wishlists = new ArrayList<>();

    // уведомления
    @OneToMany(mappedBy = "group", cascade = CascadeType.REMOVE)
    private List<NotificationLog> notificationLogs = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
