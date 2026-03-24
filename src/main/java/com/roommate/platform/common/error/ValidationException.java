package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class ValidationException extends BaseAppException {
    public ValidationException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.BAD_REQUEST);
    }
}
