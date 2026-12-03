package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.exception.InvalidPasswordResetException;

public class UserExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUser(
            InvalidUserException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidUserException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleUserNotFound(
            UserNotFoundException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), UserNotFoundException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidPasswordResetException(
            InvalidPasswordResetException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidPasswordResetException.CODE
        );
    }

}
