package com.practice.user.service;

import com.practice.user.dto.request.CreateUserRequest;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.entity.UserProfile;

import java.util.UUID;

public interface UserProfileService {
    UserProfile createUserProfile(CreateUserRequest request);
    void updateUserProfile(UUID id, UpdateProfileRequest request);
    void deleteUserProfile(UUID id);
    ProfileReadResponse findProfileById(UUID id);
}
