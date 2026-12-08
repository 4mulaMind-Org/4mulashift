package com.mulashift.user.dto;

import java.time.Instant;

import com.mulashift.user.entity.Role;

/** What the API returns about a user. It never contains the password or its hash. */
public record UserResponse(Long id, String name, String email, String phone, Role role, Instant createdAt) {
}
