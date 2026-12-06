package com.practice.wishlist.repository;

import com.practice.wishlist.entity.Wishlist;
import com.practice.user.entity.UserProfile;
import com.practice.group.entity.Group;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WishlistRepository extends JpaRepository<Wishlist, UUID> {

    List<Wishlist> findAllByUser(UserProfile user);

    List<Wishlist> findAllByGroup(Group group);

    Optional<Wishlist> findByUserAndGroup(UserProfile user, Group group);

    Optional<Wishlist> findByUser_IdAndGroup_Id(UUID userId, UUID groupId);

    boolean existsByUserAndGroup(UserProfile user, Group group);
}
