/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.exceptions;

public class InternalRuntimeException extends InternalException {

	public InternalRuntimeException(String message) {
		super(message, ErrorCode.INTERNAL_RUNTIME);
	}

	public InternalRuntimeException(String message, Throwable cause) {
		super(message, cause, ErrorCode.INTERNAL_RUNTIME);
	}
}
