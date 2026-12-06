package com.practice.user.controller;

import com.practice.auth.service.impl.CurrentUserService;
import com.practice.user.mapper.UserProfileMapper;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userService;
    private final CurrentUserService currentUserService;
    private final UserProfileMapper userProfileMapper;

    @GetMapping("/profile")
    public CurrentProfile getCurrentProfile() {
        var user = currentUserService.getCurrentUser();
        var profile = userProfileMapper.toResponse(user);
        return new CurrentProfile(user.getId(), profile.firstName(), profile.lastName(),
                profile.avatar_url(), profile.birthDate());
    }

    public record CurrentProfile(UUID id, String firstName, String lastName,
                                 String avatar_url, LocalDate birthDate) {}


    @PatchMapping("/profile")
    public ResponseEntity<HttpStatus> updateUserProfile(
            @Valid @RequestBody UpdateProfileRequest request
    ){
        userService.updateUserProfile(request);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/profile")
    public ResponseEntity<HttpStatus> deleteUserProfile(
    ){
        userService.deleteUserProfile();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/profile/{userId}")
    public ResponseEntity<ProfileReadResponse> getUserProfile(
            @PathVariable UUID userId
    ){
        var profile = userService.findProfileById(userId);
        if (!currentUserService.getCurrentUser().getId().equals(userId)) {
            profile = new ProfileReadResponse(profile.firstName(), profile.lastName(), profile.avatar_url(), null);
        }
        return ResponseEntity.ok(profile);
    }
}