package com.servicehub.auth.dto;

import com.servicehub.common.validation.annotation.ValidEmailAddress;
import com.servicehub.common.validation.annotation.ValidPhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

    public record UserSaveRequest(
            Long id,
            @NotBlank String firstName,
            String lastName,
            @NotBlank @ValidPhoneNumber String phoneNumber,
            @NotBlank @ValidEmailAddress String email,
            @Size(min = 8, max = 100) String password,
            boolean isActive
    ) {
    }
