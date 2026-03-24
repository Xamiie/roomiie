package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class GeoException extends BaseAppException {
    public GeoException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.BAD_REQUEST);
    }
}
