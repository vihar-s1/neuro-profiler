package com.over_hyped.neuro_profiler.core.infra.exceptions;

import java.util.HashMap;
import java.util.Map;

public enum ErrorCode {
    DUPLICATE_KEY(10000),
    MISSING_VALUE(10001);

    private final int code;

    ErrorCode(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
