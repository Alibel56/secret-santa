package com.practice.user.entity;

import com.practice.auth.entity.Credentials;
import com.practice.chat.entity.ChatMessage;
import com.practice.draw.entity.Draw;
import com.practice.draw.entity.DrawAssignment;
import com.practice.group.entity.Group;
import com.practice.group.entity.GroupInvitation;
import com.practice.group.entity.GroupInviteLink;
import com.practice.group.entity.GroupMember;
import com.practice.notification.entity.NotificationLog;
import com.practice.wishlist.entity.UnwantedObject;
import com.practice.wishlist.entity.Wishlist;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Builder
@Data
@Entity
@Table(name = "profile")
@AllArgsConstructor
@NoArgsConstructor
public class UserProfile  {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String avatar_url;

    private LocalDate birthDate;

    @OneToOne(
            mappedBy = "userProfile",
            cascade = CascadeType.REMOVE,
            orphanRemoval = true)
    private Credentials credentials;

    // группы которыми он владеет
    @Builder.Default
    @OneToMany(mappedBy = "owner", fetch = FetchType.LAZY)
    private List<Group> ownedGroups = new ArrayList<>();

    // группы в членстве котором он состоит
    @Builder.Default
    @OneToMany(mappedBy = "userProfile", fetch = FetchType.LAZY)
    private List<GroupMember> groupMemberships = new ArrayList<>();

    // от кого он получал приглашения
    @Builder.Default
    @OneToMany(mappedBy = "invitedUser", fetch = FetchType.LAZY)
    private List<GroupInvitation> receivedInvitations = new ArrayList<>();

    // кому он отправлял приглашения
    @Builder.Default
    @OneToMany(mappedBy = "invitedByUser", fetch = FetchType.LAZY)
    private List<GroupInvitation> sentInvitations = new ArrayList<>();

    // приглашение которые он создал
    @Builder.Default
    @OneToMany(mappedBy = "createdByUser", fetch = FetchType.LAZY)
    private List<GroupInviteLink> createdInviteLinks = new ArrayList<>();

    // созданные draw
    @Builder.Default
    @OneToMany(mappedBy = "creator")
    private List<Draw> createdDraws = new ArrayList<>();

    // кому вручает
    @Builder.Default
    @OneToMany(mappedBy = "giver")
    private List<DrawAssignment> givenAssignments = new ArrayList<>();

    // от кого получал
    @Builder.Default
    @OneToMany(mappedBy = "receiver")
    private List<DrawAssignment> receivedAssignments = new ArrayList<>();

    // список его желаний
    @Builder.Default
    @OneToMany(mappedBy = "user")
    private List<Wishlist> wishlists = new ArrayList<>();

    // список его уведомлений
    @Builder.Default
    @OneToMany(mappedBy = "recipient")
    private List<NotificationLog> receivedNotifications = new ArrayList<>();

    // отправленные сообщение
    @Builder.Default
    @OneToMany(mappedBy = "sender")
    private List<ChatMessage> sentMessages = new ArrayList<>();

    // не желательные подарки
    @Builder.Default
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UnwantedObject> unwantedObjects = new ArrayList<>();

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
