package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.domain.exception.InvalidUploadException;
import com.undercontroll.application.exception.StorageUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class StorageExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpload(InvalidUploadException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidUploadException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(StorageUnavailableException ex, HttpServletRequest request) {
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, "Armazenamento de arquivos indisponível. Tente de novo.",
                request.getRequestURI(), StorageUnavailableException.CODE, ex);
    }
}
