package com.mulashift.user.mapper;

import org.springframework.stereotype.Component;

import com.mulashift.user.dto.UserResponse;
import com.mulashift.user.entity.Role;
import com.mulashift.user.entity.User;

@Component
public class UserMapper {

    public User toEntity(String name, String email, String phone, String passwordHash, Role role) {
        return new User(name, email, phone, passwordHash, role);
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getPhone(),
                user.getRole(), user.getCreatedAt());
    }
}
