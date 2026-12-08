package com.mulashift.user.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class InvalidPasswordException extends ApiException {

    public InvalidPasswordException(String message) {
        super(HttpStatus.BAD_REQUEST, "INVALID_PASSWORD", message);
    }
}
