package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.application.exception.InsightPayloadUnreadableException;
import com.undercontroll.application.exception.InsightsDisabledException;
import com.undercontroll.application.exception.MarketDataUnavailableException;
import com.undercontroll.application.exception.MarketSnapshotAwaitingException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class MarketExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(
            MarketDataUnavailableException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                ex.getMessage(),
                request.getRequestURI(),
                MarketDataUnavailableException.CODE,
                ex
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleAwaiting(
            MarketSnapshotAwaitingException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(),
                MarketSnapshotAwaitingException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleDisabled(
            InsightsDisabledException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI(),
                InsightsDisabledException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleUnreadable(
            InsightPayloadUnreadableException ex,
            HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI(),
                InsightPayloadUnreadableException.CODE, ex);
    }
}
