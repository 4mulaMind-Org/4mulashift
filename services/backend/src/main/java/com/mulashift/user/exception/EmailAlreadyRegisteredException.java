package com.mulashift.user.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class EmailAlreadyRegisteredException extends ApiException {

    public EmailAlreadyRegisteredException() {
        super(HttpStatus.CONFLICT, "EMAIL_ALREADY_REGISTERED", "An account with this email already exists.");
    }
}
