/*
 * Created On: 2025-08-23 23:13:15
 * Project: psyche
 */
package io.foundry.psyche.core.infra.exceptions;

public enum ErrorCode {
	INTERNAL_RUNTIME(10000),
	DUPLICATE_KEY(10001),
	MISSING_VALUE(10002),
	MISSING_PROPERTY(10003),
	INACTIVE_TRANSACTION(10004),
	ENTRY_NOT_FOUND(10005);

	private final int code;

	ErrorCode(int code) {
		this.code = code;
	}

	public int getCode() {
		return code;
	}
}
