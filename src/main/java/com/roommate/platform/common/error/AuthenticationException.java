package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class AuthenticationException extends BaseAppException {
    public AuthenticationException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.UNAUTHORIZED);
    }
}
