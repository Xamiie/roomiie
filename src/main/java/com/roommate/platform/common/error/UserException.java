package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class UserException extends BaseAppException {
    public UserException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.BAD_REQUEST);
    }

    public UserException(String errorCode, String userMessage, HttpStatus status) {
        super(errorCode, userMessage, status);
    }
}
