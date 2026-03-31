package io.foundry.neuro_profiler.core.infra.exceptions;

public class MissingValueException extends InternalException {

    public MissingValueException(String field) {
        super("Value missing for field " + field, ErrorCode.MISSING_VALUE);
    }

    public MissingValueException(String message, Throwable cause) {
        super(message, cause, ErrorCode.MISSING_VALUE);
    }
}
