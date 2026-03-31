package com.over_hyped.neuro_profiler.core.infra.exceptions;

public class DuplicateKeyException extends InternalException {

    public DuplicateKeyException(String message) {
        super(message, ErrorCode.DUPLICATE_KEY);
    }

    public DuplicateKeyException(String message, Throwable cause) {
        super(message, cause, ErrorCode.DUPLICATE_KEY);
    }
}
