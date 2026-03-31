package com.over_hyped.neuro_profiler.core.infra.exceptions;

public class MissingValueException extends InternalException {

    public MissingValueException(String message) {
        super(message, ErrorCode.MISSING_VALUE);
    }

    public MissingValueException(String message, Throwable cause) {
        super(message, cause, ErrorCode.MISSING_VALUE);
    }
}
