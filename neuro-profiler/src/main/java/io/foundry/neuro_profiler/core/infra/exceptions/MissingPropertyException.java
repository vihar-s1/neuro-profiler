/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.exceptions;

public class MissingPropertyException extends InternalException {

	public MissingPropertyException(String field) {
		super("property '" + field + "' not defined", ErrorCode.MISSING_PROPERTY);
	}

	public MissingPropertyException(String message, Throwable cause) {
		super(message, cause, ErrorCode.MISSING_PROPERTY);
	}
}
