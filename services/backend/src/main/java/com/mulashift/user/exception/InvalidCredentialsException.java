package com.mulashift.user.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class InvalidCredentialsException extends ApiException {

    public InvalidCredentialsException() {
        super(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Invalid email or password.");
    }
}
