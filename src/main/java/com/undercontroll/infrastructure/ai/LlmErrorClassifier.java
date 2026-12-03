package com.undercontroll.infrastructure.ai;

import com.google.genai.errors.ApiException;
import com.undercontroll.application.exception.InsightLlmException;
import com.undercontroll.application.exception.LlmOutputException;
import com.undercontroll.domain.model.insight.LlmFailure;
import com.undercontroll.domain.model.insight.LlmFailureKind;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.time.Clock;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.concurrent.TimeoutException;
import org.springframework.ai.retry.NonTransientAiException;
import org.springframework.ai.retry.TransientAiException;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

public final class LlmErrorClassifier {

    private LlmErrorClassifier() {
    }

    public static LlmFailure classify(Throwable error) {
        return classify(error, Clock.systemUTC());
    }

    static LlmFailure classify(Throwable error, Clock clock) {
        Throwable current = error;
        int depth = 0;
        while (current != null && depth++ < 20) {
            LlmFailure failure = direct(current, clock);
            if (failure != null) {
                return failure;
            }
            current = current.getCause();
        }
        return LlmFailure.of(LlmFailureKind.UNKNOWN);
    }

    private static LlmFailure direct(Throwable error, Clock clock) {
        if (error instanceof InsightLlmException insight) {
            return insight.failure();
        }
        if (error instanceof LlmOutputException) {
            return LlmFailure.of(LlmFailureKind.INVALID_OUTPUT);
        }
        if (error instanceof RestClientResponseException response) {
            return byStatus(response.getStatusCode().value(), retryAfter(response.getResponseHeaders(), clock));
        }
        if (error instanceof WebClientResponseException response) {
            return byStatus(response.getStatusCode().value(), retryAfter(response.getHeaders(), clock));
        }
        if (error instanceof ApiException api) {
            return byStatus(api.code(), null);
        }
        if (error instanceof TimeoutException || error instanceof SocketTimeoutException
                || error instanceof HttpTimeoutException) {
            return LlmFailure.of(LlmFailureKind.TIMEOUT);
        }
        if (error instanceof TransientAiException) {
            return LlmFailure.of(LlmFailureKind.TRANSIENT);
        }
        if (error instanceof NonTransientAiException) {
            return LlmFailure.of(LlmFailureKind.CONFIG);
        }
        if (error instanceof ResourceAccessException && !hasTimeoutCause(error)) {
            return LlmFailure.of(LlmFailureKind.TRANSIENT);
        }
        if (error instanceof IOException && !hasTimeoutCause(error)) {
            return LlmFailure.of(LlmFailureKind.TRANSIENT);
        }
        return null;
    }

    static LlmFailure byStatus(int status, Duration retryAfter) {
        LlmFailureKind kind;
        if (status == 401 || status == 403) {
            kind = LlmFailureKind.AUTH;
        } else if (status == 429) {
            kind = LlmFailureKind.RATE_LIMITED;
        } else if (status == 408 || status == 504) {
            kind = LlmFailureKind.TIMEOUT;
        } else if (status >= 500) {
            kind = LlmFailureKind.TRANSIENT;
        } else if (status >= 400) {
            kind = LlmFailureKind.CONFIG;
        } else {
            kind = LlmFailureKind.UNKNOWN;
        }
        return new LlmFailure(kind, status, retryAfter);
    }

    static Duration retryAfter(HttpHeaders headers, Clock clock) {
        if (headers == null) {
            return null;
        }
        String value = headers.getFirst(HttpHeaders.RETRY_AFTER);
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        try {
            long seconds = Long.parseLong(trimmed);
            return seconds < 0 ? null : Duration.ofSeconds(seconds);
        } catch (NumberFormatException notSeconds) {
            try {
                Duration until = Duration.between(clock.instant(),
                        ZonedDateTime.parse(trimmed, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant());
                return until.isNegative() ? Duration.ZERO : until;
            } catch (DateTimeParseException invalid) {
                return null;
            }
        }
    }

    private static boolean hasTimeoutCause(Throwable error) {
        Throwable current = error.getCause();
        while (current != null) {
            if (current instanceof SocketTimeoutException || current instanceof HttpTimeoutException
                    || current instanceof TimeoutException) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
