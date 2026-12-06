package com.practice.wishlist.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.draw.service.DrawService;
import com.practice.group.entity.Group;
import com.practice.group.entity.GroupMember;
import com.practice.group.repository.GroupMemberRepository;
import com.practice.user.entity.UserProfile;
import com.practice.wishlist.dto.request.WishlistCreateRequest;
import com.practice.wishlist.dto.response.RecipientPreferencesResponse;
import com.practice.wishlist.dto.response.WishlistReadResponse;
import com.practice.wishlist.entity.Wishlist;
import com.practice.wishlist.mapper.UnwantedObjectMapper;
import com.practice.wishlist.mapper.WishlistMapper;
import com.practice.wishlist.repository.UnwantedObjectRepository;
import com.practice.wishlist.repository.WishlistRepository;
import com.practice.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class WishlistServiceImpl implements WishlistService {

    private final WishlistRepository wishlistRepository;
    private final WishlistMapper wishListMapper;
    private final CurrentUserService currentUserService;
    private final DrawService drawService;
    private final GroupMemberRepository groupMemberRepository;
    private final UnwantedObjectRepository unwantedObjectRepository;
    private final UnwantedObjectMapper unwantedObjectMapper;

    @Override
    public WishlistReadResponse createWishlist(WishlistCreateRequest request) {
        UserProfile currentUser = currentUserService.getCurrentUser();
        Group group = findGroupById(currentUser, request.groupId());

        if (wishlistRepository.existsByUserAndGroup(currentUser, group)) {
            throw new IllegalStateException("User already has a wishlist in this group");
        }

        Wishlist wishlist = new Wishlist();
        wishlist.setUser(currentUser);
        wishlist.setGroup(group);

        currentUser.getWishlists().add(wishlist);
        group.getWishlists().add(wishlist);

        return wishListMapper.toResponse(wishlistRepository.save(wishlist));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WishlistReadResponse> findMyWishlists() {
        return wishlistRepository.findAllByUser(currentUserService.getCurrentUser()).stream()
                .map(wishListMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WishlistReadResponse findWishlist(UUID wishlistId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        for (Wishlist wishlist: currentUser.getWishlists()){
            if (wishlist.getId().equals(wishlistId)) {
                return wishListMapper.toResponse(wishlist);
            }
        }
        throw new ResourceNotFoundException("Wishlist not found");
    }

    @Override
    @Transactional(readOnly = true)
    public RecipientPreferencesResponse findRecipientPreferences(UUID drawId) {
        var assignment = drawService.findMyAssignment(drawId);
        UUID groupId = assignment.getGroupId();
        UUID receiverId = assignment.getReceiverId();
        if (!groupMemberRepository.existsByGroup_IdAndUserProfile_Id(groupId, receiverId)) {
            throw new ResourceNotFoundException("Recipient is no longer in this group");
        }

        var items = wishlistRepository.findByUser_IdAndGroup_Id(receiverId, groupId)
                .map(wishListMapper::toResponse)
                .map(WishlistReadResponse::items)
                .orElseGet(List::of);
        var unwanted = unwantedObjectMapper.toResponseList(unwantedObjectRepository.findAllByUser_Id(receiverId));
        return new RecipientPreferencesResponse(items, unwanted);
    }

    @Override
    public void deleteWishlist(UUID wishlistId) {
        UserProfile currentUser = currentUserService.getCurrentUser();

        Wishlist wishlist = currentUser.getWishlists().stream()
                .filter(item -> item.getId().equals(wishlistId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Wishlist not found"));
        wishlistRepository.delete(wishlist);
    }

    public Group findGroupById(UserProfile currentUser, UUID groupId) {
        for (GroupMember member: currentUser.getGroupMemberships()){
            if (member.getGroup().getId().equals(groupId)){
                return member.getGroup();
            }
        }
        throw new ResourceNotFoundException("Group not found");
    }
}
