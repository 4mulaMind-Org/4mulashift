package com.mulashift.lead.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class IdempotencyKeyReusedException extends ApiException {

    public IdempotencyKeyReusedException() {
        super(HttpStatus.CONFLICT, "IDEMPOTENCY_KEY_REUSED",
                "This Idempotency-Key was already used with different request data.");
    }
}
