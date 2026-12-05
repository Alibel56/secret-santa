package com.practice.user.dto.response;

import java.time.LocalDate;

public record ProfileReadResponse(
        String firstName,
        String lastName,
        String avatar_url,
        LocalDate birthDate
) {}