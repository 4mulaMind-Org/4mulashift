package com.mulashift.lead.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class InvalidIdempotencyKeyException extends ApiException {

    public InvalidIdempotencyKeyException() {
        super(HttpStatus.BAD_REQUEST, "INVALID_IDEMPOTENCY_KEY",
                "A non-blank Idempotency-Key header of at most 100 characters is required.");
    }
}
