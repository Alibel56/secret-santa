package com.practice.user.service.impl;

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

    @Override
    public UserProfile createUserProfile(CreateUserRequest request) {
        UserProfile userProfile = userProfileMapper.toEntity(request);
        return userProfileRepository.save(userProfile);
    }

    @Override
    public void updateUserProfile(UUID id, UpdateProfileRequest request) {
        UserProfile profile = userProfileRepository.findById(id).
                orElseThrow(() -> new RuntimeException("UserProfile Not Found"));

        userProfileMapper.updateEntity(request, profile);
        userProfileRepository.save(profile);
    }

    @Override
    public void deleteUserProfile(UUID id) {
        userProfileRepository.deleteById(id);
    }

    @Override
    public ProfileReadResponse findProfileById(UUID id) {
        UserProfile profile = userProfileRepository.findById(id).
                orElseThrow(() -> new RuntimeException("UserProfile Not Found"));

        return userProfileMapper.toResponse(profile);
    }

}