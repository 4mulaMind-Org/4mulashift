package com.mulashift.user.dto;

import com.mulashift.user.entity.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Pattern(regexp = "^\\+?[0-9]{10,15}$", message = "must be 10 to 15 digits, optionally starting with +") String phone,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotNull Role role) {
}
