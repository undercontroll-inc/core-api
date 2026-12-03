package com.undercontroll.presentation.rest.handler;

import com.undercontroll.domain.exception.InvalidOrderItemException;
import com.undercontroll.domain.exception.OrderItemNotFoundException;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class OrderItemExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleOrderItemNotFound(
            OrderItemNotFoundException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), OrderItemNotFoundException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidOrderItem(
            InvalidOrderItemException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidOrderItemException.CODE
        );
    }

}
