package com.undercontroll.infrastructure.handler;

import com.undercontroll.application.controller.impl.*;
import com.undercontroll.application.dto.common.ExceptionHandlerResponse;
import com.undercontroll.domain.exception.DeliveryStateConflictException;
import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.exception.TicketNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {TicketController.class, TicketAdminController.class})
public class TicketExceptionHandler extends GenericExceptionHandler {
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    ResponseEntity<ExceptionHandlerResponse> malformed(Exception ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid ticket request", request.getRequestURI(), VALIDATION_ERROR);
    }

    @ExceptionHandler(InvalidTicketException.class)
    ResponseEntity<ExceptionHandlerResponse> invalid(InvalidTicketException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidTicketException.CODE);
    }

    @ExceptionHandler(TicketNotFoundException.class)
    ResponseEntity<ExceptionHandlerResponse> missing(TicketNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), TicketNotFoundException.CODE);
    }

    @ExceptionHandler(DeliveryStateConflictException.class)
    ResponseEntity<ExceptionHandlerResponse> conflict(DeliveryStateConflictException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), DeliveryStateConflictException.CODE);
    }
}
