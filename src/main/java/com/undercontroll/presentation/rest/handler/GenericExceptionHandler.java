package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponseFieldError;
import org.springframework.web.servlet.HandlerMapping;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Order(Ordered.LOWEST_PRECEDENCE - 1)
public abstract class GenericExceptionHandler {

    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String INTERNAL_SERVER_ERROR = "INTERNAL_SERVER_ERROR";
    public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";

    protected ResponseEntity<ExceptionHandlerResponse> buildErrorResponse(HttpStatus status, String message, String path) {
        return buildErrorResponse(status, message, path, null, null, null);
    }

    protected ResponseEntity<ExceptionHandlerResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            String code
    ) {
        return buildErrorResponse(status, message, path, code, null, null);
    }

    protected ResponseEntity<ExceptionHandlerResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            String code,
            List<ExceptionHandlerResponseFieldError> errors
    ) {
        return buildErrorResponse(status, message, path, code, errors, null);
    }

    protected ResponseEntity<ExceptionHandlerResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            String code,
            Throwable cause
    ) {
        return buildErrorResponse(status, message, path, code, null, cause);
    }

    protected ResponseEntity<ExceptionHandlerResponse> buildErrorResponse(
            HttpStatus status,
            String message,
            String path,
            String code,
            List<ExceptionHandlerResponseFieldError> errors,
            Throwable cause
    ) {
        logHttpError(status, code, cause);
        ExceptionHandlerResponse error = new ExceptionHandlerResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                path,
                LocalDateTime.now(ZoneOffset.UTC),
                code,
                errors);

        return new ResponseEntity<>(error, status);
    }

    private void logHttpError(HttpStatus status, String code, Throwable cause) {
        if (status.is5xxServerError()) {
            String route = RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
                    ? java.util.Objects.toString(attrs.getRequest().getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE), "unmatched") : "unmatched";
            log.atError().addKeyValue("route", route).addKeyValue("event", "http.error").addKeyValue("status", status.value())
                    .addKeyValue("code", code).addKeyValue("exception", cause == null ? null : cause.getClass().getName())
                    .addKeyValue("stack", cause == null ? null : java.util.Arrays.stream(cause.getStackTrace())
                            .limit(12).map(StackTraceElement::toString).toList())
                    .log("Request processing failed");
        }
    }
}
