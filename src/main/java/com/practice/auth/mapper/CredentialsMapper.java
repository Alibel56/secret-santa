package com.practice.auth.mapper;

import com.practice.auth.dto.request.RegisterRequest;
import com.practice.auth.entity.Credentials;
import com.practice.user.entity.UserProfile;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CredentialsMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "userProfile", source = "user")
    @Mapping(target = "email", source = "request.email")
    @Mapping(target = "passwordHash", source = "passwordHash")
    @Mapping(target = "role", constant = "USER")
    @Mapping(target = "verified", constant = "false")
    @Mapping(target = "emailVerificationTokenHash", ignore = true)
    @Mapping(target = "emailVerificationExpiresAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Credentials toEntity(
            RegisterRequest request,
            String passwordHash,
            UserProfile user
    );
}