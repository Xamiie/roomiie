package com.roommate.platform.common.error;

import org.springframework.http.HttpStatus;

public class PaymentException extends BaseAppException {
    public PaymentException(String errorCode, String userMessage) {
        super(errorCode, userMessage, HttpStatus.BAD_REQUEST);
    }
}
