package com.undercontroll.presentation.rest.handler;

import com.undercontroll.domain.exception.InvalidDemandException;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class DemandExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDemandException(
            InvalidDemandException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidDemandException.CODE
        );
    }

}
