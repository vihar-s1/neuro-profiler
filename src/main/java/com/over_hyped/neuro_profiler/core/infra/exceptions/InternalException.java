package com.over_hyped.neuro_profiler.core.infra.exceptions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class InternalException extends RuntimeException {

    private final String errorId;
    private final int errorCode;
    private final Map<String, Object> additionalDetails;

    public InternalException(String message, ErrorCode errorCode) {
        super(message);
        this.errorId = UUID.randomUUID().toString();
        this.errorCode = errorCode.getCode();
        this.additionalDetails = new HashMap<>();
    }

    public InternalException(String message, Throwable cause, ErrorCode errorCode) {
        super(message, cause);
        this.errorId = UUID.randomUUID().toString();
        this.errorCode = errorCode.getCode();
        this.additionalDetails = new HashMap<>();
    }

    public String getErrorId() {
        return errorId;
    }

    public int getErrorCode() {
        return errorCode;
    }
}
