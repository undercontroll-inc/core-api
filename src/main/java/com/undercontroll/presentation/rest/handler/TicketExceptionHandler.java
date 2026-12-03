package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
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
import com.undercontroll.presentation.rest.controller.TicketAdminController;
import com.undercontroll.presentation.rest.controller.TicketController;

public class TicketExceptionHandler extends GenericExceptionHandler {
    ResponseEntity<ExceptionHandlerResponse> malformed(Exception ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Invalid ticket request", request.getRequestURI(), VALIDATION_ERROR);
    }

    ResponseEntity<ExceptionHandlerResponse> invalid(InvalidTicketException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidTicketException.CODE);
    }

    ResponseEntity<ExceptionHandlerResponse> missing(TicketNotFoundException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), TicketNotFoundException.CODE);
    }

    ResponseEntity<ExceptionHandlerResponse> conflict(DeliveryStateConflictException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), DeliveryStateConflictException.CODE);
    }
}
