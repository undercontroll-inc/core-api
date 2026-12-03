package com.undercontroll.presentation.rest.handler;

import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponseFieldError;
import com.undercontroll.application.exception.LabelReadingUnavailableException;
import com.undercontroll.application.exception.PdfGenerationException;
import com.undercontroll.application.exception.TempFileException;
import com.undercontroll.application.exception.TemplateLoadException;
import com.undercontroll.domain.exception.ImmutableOrderException;
import com.undercontroll.domain.exception.InsufficientComponentException;
import com.undercontroll.domain.exception.InvalidDeleteOrderException;
import com.undercontroll.domain.exception.InvalidLabelReadingException;
import com.undercontroll.domain.exception.InvalidOrderDateException;
import com.undercontroll.domain.exception.InvalidOrderPhotoException;
import com.undercontroll.domain.exception.InvalidOrderTransitionException;
import com.undercontroll.domain.exception.InvalidUpdateOrderException;
import com.undercontroll.domain.exception.OrderBudgetEmptyException;
import com.undercontroll.domain.exception.OrderConcurrentUpdateException;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.exception.OrderPhotoLimitException;
import com.undercontroll.domain.exception.OrderPhotoNotFoundException;
import com.undercontroll.domain.exception.OrderStatusPatchNotAllowedException;
import com.undercontroll.domain.exception.TrackingNotFoundException;
import com.undercontroll.domain.exception.UnauthorizedOrderOperationException;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class OrderExceptionHandler extends GenericExceptionHandler {

    public ResponseEntity<ExceptionHandlerResponse> handleOrderNotFound(
            OrderNotFoundException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), OrderNotFoundException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleUnauthorizedOrderOperation(
            UnauthorizedOrderOperationException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI(), UnauthorizedOrderOperationException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDeleteOrderException(
            InvalidDeleteOrderException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidDeleteOrderException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidOrderDateException(
            InvalidOrderDateException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidOrderDateException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpdateOrderException(
            InvalidUpdateOrderException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidUpdateOrderException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleImmutableOrderException(
            ImmutableOrderException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), ImmutableOrderException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInsuficientComponentException(
            InsufficientComponentException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), request.getRequestURI(), InsufficientComponentException.CODE
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handlePdfGenerationException(
            PdfGenerationException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI(), PdfGenerationException.CODE, ex
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleTemplateLoadException(
            TemplateLoadException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI(), TemplateLoadException.CODE, ex
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleTempFileException(
            TempFileException ex, HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), request.getRequestURI(), TempFileException.CODE, ex
        );
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidTransition(
            InvalidOrderTransitionException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), InvalidOrderTransitionException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleConcurrentUpdate(
            OrderConcurrentUpdateException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, "O pedido foi alterado por outra pessoa. Atualize e tente de novo.",
                request.getRequestURI(), OrderConcurrentUpdateException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleOptimisticLock(
            ObjectOptimisticLockingFailureException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, "O pedido foi alterado por outra pessoa. Atualize e tente de novo.",
                request.getRequestURI(), OrderConcurrentUpdateException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleBudgetEmpty(
            OrderBudgetEmptyException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), OrderBudgetEmptyException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleStatusPatch(
            OrderStatusPatchNotAllowedException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), VALIDATION_ERROR,
                List.of(new ExceptionHandlerResponseFieldError("status", ex.getMessage())));
    }

    public ResponseEntity<ExceptionHandlerResponse> handleTrackingNotFound(
            TrackingNotFoundException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), TrackingNotFoundException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidPhoto(
            InvalidOrderPhotoException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidOrderPhotoException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handlePhotoLimit(
            OrderPhotoLimitException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI(), OrderPhotoLimitException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handlePhotoNotFound(
            OrderPhotoNotFoundException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), OrderPhotoNotFoundException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleInvalidLabel(
            InvalidLabelReadingException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI(), InvalidLabelReadingException.CODE);
    }

    public ResponseEntity<ExceptionHandlerResponse> handleLabelUnavailable(
            LabelReadingUnavailableException ex, HttpServletRequest request
    ) {
        return buildErrorResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage(), request.getRequestURI(),
                LabelReadingUnavailableException.CODE, ex.getCause());
    }
}
