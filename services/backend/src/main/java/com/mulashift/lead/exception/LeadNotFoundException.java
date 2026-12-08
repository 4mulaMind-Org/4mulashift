package com.mulashift.lead.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;

public class LeadNotFoundException extends ApiException {

    public LeadNotFoundException(Long id) {
        super(HttpStatus.NOT_FOUND, "LEAD_NOT_FOUND", "Move request " + id + " was not found.");
    }
}
