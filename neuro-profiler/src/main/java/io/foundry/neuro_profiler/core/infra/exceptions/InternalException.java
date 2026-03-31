/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.exceptions;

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

	public Map<String, Object> getAdditionalDetails() {
		return additionalDetails;
	}	

	public void addAdditionalDetail(String key, Object value) {
		additionalDetails.put(key, value);
	}
}
