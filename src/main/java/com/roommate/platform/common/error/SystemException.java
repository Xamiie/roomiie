package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class SystemException extends BaseAppException {
    public SystemException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public SystemException(String errorCode, String userMessage, Throwable cause) {
        super(errorCode, userMessage, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}
