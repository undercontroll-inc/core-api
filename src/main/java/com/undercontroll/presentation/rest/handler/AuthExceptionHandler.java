package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.domain.exception.InvalidAuthException;
import com.undercontroll.domain.exception.InvalidTokenException;
import com.undercontroll.application.exception.TokenGenerationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class AuthExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidAuth(
            InvalidAuthException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI(), InvalidAuthException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidToken(
            InvalidTokenException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI(), ex.getErrorCode()
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleTokenGeneration(
            TokenGenerationException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                ex.getMessage(),
                request.getRequestURI(),
                TokenGenerationException.CODE,
                ex
        );
    }

}
