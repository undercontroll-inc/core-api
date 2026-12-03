package com.undercontroll.domain.model.insight;

public enum LlmFailureKind {
    TRANSIENT,
    RATE_LIMITED,
    TIMEOUT,
    AUTH,
    CONFIG,
    INVALID_OUTPUT,
    UNKNOWN
}
