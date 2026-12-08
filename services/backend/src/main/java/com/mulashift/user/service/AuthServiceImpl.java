package com.mulashift.user.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.mulashift.user.dto.LoginRequest;
import com.mulashift.user.dto.LoginResponse;
import com.mulashift.user.exception.InvalidCredentialsException;
import com.mulashift.user.security.AuthenticatedUser;
import com.mulashift.user.security.JwtTokenService;

@Service
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserService userService;

    public AuthServiceImpl(
            AuthenticationManager authenticationManager,
            JwtTokenService jwtTokenService,
            UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
        this.userService = userService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        final Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        } catch (AuthenticationException ex) {
            throw new InvalidCredentialsException();
        }
        AuthenticatedUser user = (AuthenticatedUser) authentication.getPrincipal();
        return jwtTokenService.issue(user, userService.getById(user.getId()));
    }
}
