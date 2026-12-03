package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.undercontroll.domain.exception.ComponentNotFoundException;
import com.undercontroll.domain.exception.InvalidDeleteComponentException;
import com.undercontroll.domain.exception.InvalidUpdateComponentException;
import com.undercontroll.domain.exception.InvalidComponentCreationException;

public class ComponentExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidComponentCreationException(
            InvalidComponentCreationException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidComponentCreationException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpdateComponentException(
            InvalidUpdateComponentException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidUpdateComponentException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleComponentNotFoundException(
            ComponentNotFoundException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), ComponentNotFoundException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDeleteComponentException(
            InvalidDeleteComponentException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidDeleteComponentException.CODE
        );
    }

}
