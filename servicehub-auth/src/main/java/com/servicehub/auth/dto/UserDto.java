package com.servicehub.auth.dto;

import com.servicehub.common.enums.UserRole;

public record UserDto(
        Long id, String firstName, String lastName, String phoneNumber, String email, UserRole role
) {}
