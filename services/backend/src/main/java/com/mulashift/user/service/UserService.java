package com.mulashift.user.service;

import com.mulashift.user.dto.RegisterRequest;
import com.mulashift.user.dto.UserResponse;

/** User operations. Other modules depend on this interface, never on the repository. */
public interface UserService {

    UserResponse register(RegisterRequest request);

    UserResponse getById(Long id);
}
