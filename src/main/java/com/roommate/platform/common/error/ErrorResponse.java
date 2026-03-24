package com.roommate.platform.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    private final OffsetDateTime timestamp;
    private final int status;
    private final String error;
    private final String code;
    private final String message;
    private final String details;
    private final String path;
    private final String traceId;
    private final List<ValidationError> errors;

    @Getter
    @Builder
    public static class ValidationError {
        private final String field;
        private final String message;
    }
}
