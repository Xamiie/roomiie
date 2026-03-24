package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class SubscriptionException extends BaseAppException {
    public SubscriptionException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.FORBIDDEN);
    }
}
