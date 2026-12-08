package com.mulashift.user.service;

import com.mulashift.user.dto.LoginRequest;
import com.mulashift.user.dto.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);
}
