package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class ListingException extends BaseAppException {
    public ListingException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.BAD_REQUEST);
    }

    public ListingException(String errorCode, String userMessage, HttpStatus status) {
        super(errorCode, userMessage, status);
    }
}
