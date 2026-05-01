/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.core.infra.exceptions;

public class DuplicateKeyException extends InternalException {

	public DuplicateKeyException(String message) {
		super(message, ErrorCode.DUPLICATE_KEY);
	}

	public DuplicateKeyException(String message, Throwable cause) {
		super(message, cause, ErrorCode.DUPLICATE_KEY);
	}
}
