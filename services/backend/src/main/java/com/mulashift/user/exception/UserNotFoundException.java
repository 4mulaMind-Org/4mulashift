package com.mulashift.user.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class UserNotFoundException extends ApiException {

    public UserNotFoundException(Long id) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", "User not found: " + id);
    }
}
