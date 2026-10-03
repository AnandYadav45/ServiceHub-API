package com.servicehub.common.security;

public record AuthenticatedUser(
        Long userId,
        String role
) {
}
