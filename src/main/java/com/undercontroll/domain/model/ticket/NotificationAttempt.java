package com.undercontroll.domain.model.ticket;

import java.time.Duration;

public record NotificationAttempt(NotificationOutcome outcome, Duration retryAfter, String reason) {
    public NotificationAttempt(NotificationOutcome outcome, Duration retryAfter) {
        this(outcome, retryAfter, outcome.name());
    }
}
