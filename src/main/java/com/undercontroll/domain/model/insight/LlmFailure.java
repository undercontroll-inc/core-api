package com.undercontroll.domain.model.insight;

import java.time.Duration;

public record LlmFailure(LlmFailureKind kind, Integer httpStatus, Duration retryAfter) {

    public static LlmFailure of(LlmFailureKind kind) {
        return new LlmFailure(kind, null, null);
    }

    public boolean retryable() {
        return kind == LlmFailureKind.TRANSIENT || kind == LlmFailureKind.RATE_LIMITED || kind == LlmFailureKind.TIMEOUT;
    }
}
