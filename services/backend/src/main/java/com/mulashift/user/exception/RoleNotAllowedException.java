package com.mulashift.user.exception;

import org.springframework.http.HttpStatus;

import com.mulashift.common.exception.ApiException;
import com.mulashift.user.entity.Role;

public class RoleNotAllowedException extends ApiException {

    public RoleNotAllowedException(Role role) {
        super(HttpStatus.BAD_REQUEST, "ROLE_NOT_ALLOWED",
                "Role " + role + " cannot be chosen at registration. Allowed roles: CUSTOMER, VENDOR.");
    }
}
