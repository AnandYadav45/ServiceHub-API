package com.servicehub.auth.dto;

import com.servicehub.common.validation.annotation.ValidPhoneNumber;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank String firstName,
        String lastName,
        @ValidPhoneNumber String phoneNumber,
        @NotBlank String email,
        @NotBlank @Size(min = 8, max = 100) String password
) {
}
