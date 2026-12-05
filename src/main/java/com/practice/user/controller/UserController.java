package com.practice.user.controller;

import com.practice.user.dto.request.CreateUserRequest;
import com.practice.user.dto.request.UpdateProfileRequest;
import com.practice.user.dto.response.ProfileReadResponse;
import com.practice.user.service.UserProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserProfileService userService;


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
        return ResponseEntity.ok(userService.findProfileById(userId));
    }
}