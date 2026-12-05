package com.practice.draw.entity;

import com.practice.group.entity.Group;
import com.practice.user.entity.UserProfile;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Data
@Entity
@Table(name = "draws")
public class Draw {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private UserProfile creator;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DrawStatus status = DrawStatus.CREATED;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    @OneToMany(
            mappedBy = "draw",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<DrawAssignment> assignments = new ArrayList<>();
}