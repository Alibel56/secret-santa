package com.practice.user.service.impl;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.common.exception.ResourceNotFoundException;
import com.practice.user.dto.request.CreateUserRequest;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.entity.UserProfile;
import com.practice.user.mapper.UserProfileMapper;
import com.practice.user.repository.UserProfileRepository;
import com.practice.user.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserProfileServiceImpl implements UserProfileService {

    private final UserProfileRepository userProfileRepository;
    private final UserProfileMapper userProfileMapper;
    private final CurrentUserService currentUserService;

    @Override
    public UserProfile createUserProfile(CreateUserRequest request) {
        UserProfile userProfile = userProfileMapper.toEntity(request);
        return userProfileRepository.save(userProfile);
    }

    @Override
    public void updateUserProfile(UpdateProfileRequest request) {
        UserProfile profile = userProfileRepository.findById(currentUserService.getCurrentUser().getId()).
                orElseThrow(() -> new ResourceNotFoundException("UserProfile Not Found"));

        userProfileMapper.updateEntity(request, profile);
        userProfileRepository.save(profile);
    }

    @Override
    public void deleteUserProfile() {
        userProfileRepository.deleteById(currentUserService.getCurrentUser().getId());
    }

    @Override
    public ProfileReadResponse findProfileById(UUID id) {
        UserProfile profile = userProfileRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("UserProfile Not Found"));

        return userProfileMapper.toResponse(profile);
    }

}