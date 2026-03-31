/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.exceptions;

public class MissingValueException extends InternalException {

	public MissingValueException(String field) {
		super("Value missing for field " + field, ErrorCode.MISSING_VALUE);
	}

	public MissingValueException(String field, Throwable cause) {
		super("Value missing for field " + field, cause, ErrorCode.MISSING_VALUE);
	}
}
