package com.undercontroll.presentation.rest.handler;

import com.undercontroll.domain.exception.UserAccessDeniedException;
import com.undercontroll.application.exception.AnaUnavailableException;
import com.undercontroll.application.exception.ConversationBusyException;
import com.undercontroll.application.exception.InsightPayloadUnreadableException;
import com.undercontroll.application.exception.InsightsDisabledException;
import com.undercontroll.application.exception.LabelReadingUnavailableException;
import com.undercontroll.application.exception.MailSendingException;
import com.undercontroll.application.exception.MarketDataUnavailableException;
import com.undercontroll.application.exception.MarketSnapshotAwaitingException;
import com.undercontroll.application.exception.PdfGenerationException;
import com.undercontroll.application.exception.StockImportUnavailableException;
import com.undercontroll.application.exception.StorageUnavailableException;
import com.undercontroll.application.exception.TempFileException;
import com.undercontroll.application.exception.TemplateLoadException;
import com.undercontroll.application.exception.TokenGenerationException;
import com.undercontroll.application.exception.TranscriptionUnavailableException;
import com.undercontroll.domain.exception.AnnouncementNotFoundException;
import com.undercontroll.domain.exception.ComponentNotFoundException;
import com.undercontroll.domain.exception.ConversationNotFoundException;
import com.undercontroll.domain.exception.DeliveryStateConflictException;
import com.undercontroll.domain.exception.ImmutableOrderException;
import com.undercontroll.domain.exception.InsufficientComponentException;
import com.undercontroll.domain.exception.InvalidAnnouncementException;
import com.undercontroll.domain.exception.InvalidAuthException;
import com.undercontroll.domain.exception.InvalidChatHistoryRequestException;
import com.undercontroll.domain.exception.InvalidComponentCreationException;
import com.undercontroll.domain.exception.InvalidDeleteComponentException;
import com.undercontroll.domain.exception.InvalidDeleteOrderException;
import com.undercontroll.domain.exception.InvalidDemandException;
import com.undercontroll.domain.exception.InvalidLabelReadingException;
import com.undercontroll.domain.exception.InvalidOrderDateException;
import com.undercontroll.domain.exception.InvalidOrderItemException;
import com.undercontroll.domain.exception.InvalidOrderPhotoException;
import com.undercontroll.domain.exception.InvalidOrderTransitionException;
import com.undercontroll.domain.exception.InvalidPasswordResetException;
import com.undercontroll.domain.exception.InvalidStockImportException;
import com.undercontroll.domain.exception.InvalidTicketException;
import com.undercontroll.domain.exception.InvalidTokenException;
import com.undercontroll.domain.exception.InvalidTranscriptionException;
import com.undercontroll.domain.exception.InvalidUpdateComponentException;
import com.undercontroll.domain.exception.InvalidUpdateOrderException;
import com.undercontroll.domain.exception.InvalidUploadException;
import com.undercontroll.domain.exception.InvalidUserException;
import com.undercontroll.domain.exception.OrderBudgetEmptyException;
import com.undercontroll.domain.exception.OrderConcurrentUpdateException;
import com.undercontroll.domain.exception.OrderItemNotFoundException;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.exception.OrderPhotoLimitException;
import com.undercontroll.domain.exception.OrderPhotoNotFoundException;
import com.undercontroll.domain.exception.OrderStatusPatchNotAllowedException;
import com.undercontroll.domain.exception.StockImportComponentNotFoundException;
import com.undercontroll.domain.exception.StockImportInvalidStateException;
import com.undercontroll.domain.exception.StockImportNotFoundException;
import com.undercontroll.domain.exception.StockImportValidationException;
import com.undercontroll.domain.exception.TicketNotFoundException;
import com.undercontroll.domain.exception.TrackingNotFoundException;
import com.undercontroll.domain.exception.UnauthorizedOrderOperationException;
import com.undercontroll.domain.exception.UserNotFoundException;
import com.undercontroll.presentation.rest.controller.StockImportController;
import com.undercontroll.presentation.rest.controller.TicketAdminController;
import com.undercontroll.presentation.rest.controller.TicketController;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponse;
import com.undercontroll.presentation.rest.response.common.ExceptionHandlerResponseFieldError;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.HandlerMapping;

@Order(Ordered.LOWEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler extends GenericExceptionHandler {

    private final AnnouncementExceptionHandler announcementErrors = new AnnouncementExceptionHandler();
    private final AuthExceptionHandler authErrors = new AuthExceptionHandler();
    private final ChatExceptionHandler chatErrors = new ChatExceptionHandler();
    private final ComponentExceptionHandler componentErrors = new ComponentExceptionHandler();
    private final DemandExceptionHandler demandErrors = new DemandExceptionHandler();
    private final MailExceptionHandler mailErrors = new MailExceptionHandler();
    private final MarketExceptionHandler marketErrors = new MarketExceptionHandler();
    private final OrderExceptionHandler orderErrors = new OrderExceptionHandler();
    private final OrderItemExceptionHandler orderItemErrors = new OrderItemExceptionHandler();
    private final StockImportExceptionHandler stockImportErrors = new StockImportExceptionHandler();
    private final StorageExceptionHandler storageErrors = new StorageExceptionHandler();
    private final TicketExceptionHandler ticketErrors = new TicketExceptionHandler();
    private final TranscriptionExceptionHandler transcriptionErrors = new TranscriptionExceptionHandler();
    private final UserExceptionHandler userErrors = new UserExceptionHandler();

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleMethodArgumentNotValidException(
            MethodArgumentNotValidException e,
            HttpServletRequest request
    ) {
        List<ExceptionHandlerResponseFieldError> fieldErrors = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new ExceptionHandlerResponseFieldError(error.getField(), error.getDefaultMessage()))
                .toList();

        return this.buildErrorResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                request.getRequestURI(),
                VALIDATION_ERROR,
                fieldErrors
        );
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException e,
            HttpServletRequest request
    ) {
        if (handles(request, StockImportController.class)) {
            return stockImportErrors.handleMediaType(e, request);
        }
        return this.buildErrorResponse(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content-Type " + e.getContentType() + " is not supported here; supported: " + e.getSupportedMediaTypes(),
                request.getRequestURI(),
                VALIDATION_ERROR
        );
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException e,
            HttpServletRequest request
    ) {
        ResponseEntity<ExceptionHandlerResponse> response = this.buildErrorResponse(
                HttpStatus.METHOD_NOT_ALLOWED,
                "Method " + e.getMethod() + " is not supported here; supported: " + e.getSupportedHttpMethods(),
                request.getRequestURI(),
                METHOD_NOT_ALLOWED
        );
        HttpHeaders headers = new HttpHeaders();
        headers.putAll(response.getHeaders());
        if (e.getSupportedHttpMethods() != null) {
            headers.setAllow(e.getSupportedHttpMethods());
        }
        return new ResponseEntity<>(response.getBody(), headers, response.getStatusCode());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnexpectedException(
            Exception e,
            HttpServletRequest request
    ) {
        return this.buildErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred while processing the request",
                request.getRequestURI(),
                INTERNAL_SERVER_ERROR,
                e
        );
    }


    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ExceptionHandlerResponse> handleMalformed(Exception ex, HttpServletRequest request) {
        if (handles(request, TicketController.class) || handles(request, TicketAdminController.class)) {
            return ticketErrors.malformed(ex, request);
        }
        if (handles(request, StockImportController.class)) {
            return stockImportErrors.handleUnreadable(ex, request);
        }
        return handleUnexpectedException(ex, request);
    }

    private static boolean handles(HttpServletRequest request, Class<?> controllerType) {
        Object handler = request.getAttribute(HandlerMapping.BEST_MATCHING_HANDLER_ATTRIBUTE);
        return handler instanceof HandlerMethod method && controllerType.isAssignableFrom(method.getBeanType());
    }

    @ExceptionHandler(AnnouncementNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleAnnouncementNotFoundException(AnnouncementNotFoundException ex, HttpServletRequest request) {
        return announcementErrors.handleAnnouncementNotFoundException(ex, request);
    }

    @ExceptionHandler(InvalidAnnouncementException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidAnnouncementException(InvalidAnnouncementException ex, HttpServletRequest request) {
        return announcementErrors.handleInvalidAnnouncementException(ex, request);
    }

    @ExceptionHandler(InvalidAuthException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidAuth(InvalidAuthException ex, HttpServletRequest request) {
        return authErrors.handleInvalidAuth(ex, request);
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidToken(InvalidTokenException ex, HttpServletRequest request) {
        return authErrors.handleInvalidToken(ex, request);
    }

    @ExceptionHandler(TokenGenerationException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleTokenGeneration(TokenGenerationException ex, HttpServletRequest request) {
        return authErrors.handleTokenGeneration(ex, request);
    }

    @ExceptionHandler(ConversationBusyException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleBusy(ConversationBusyException ex, HttpServletRequest request) {
        return chatErrors.handleBusy(ex, request);
    }

    @ExceptionHandler(ConversationNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleConversationNotFound(ConversationNotFoundException ex, HttpServletRequest request) {
        return chatErrors.handleConversationNotFound(ex, request);
    }

    @ExceptionHandler(InvalidChatHistoryRequestException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidHistoryRequest(InvalidChatHistoryRequestException ex, HttpServletRequest request) {
        return chatErrors.handleInvalidHistoryRequest(ex, request);
    }

    @ExceptionHandler(AnaUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(AnaUnavailableException ex, HttpServletRequest request) {
        return chatErrors.handleUnavailable(ex, request);
    }

    @ExceptionHandler(InvalidComponentCreationException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidComponentCreationException(InvalidComponentCreationException ex, HttpServletRequest request) {
        return componentErrors.handleInvalidComponentCreationException(ex, request);
    }

    @ExceptionHandler(InvalidUpdateComponentException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpdateComponentException(InvalidUpdateComponentException ex, HttpServletRequest request) {
        return componentErrors.handleInvalidUpdateComponentException(ex, request);
    }

    @ExceptionHandler(ComponentNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleComponentNotFoundException(ComponentNotFoundException ex, HttpServletRequest request) {
        return componentErrors.handleComponentNotFoundException(ex, request);
    }

    @ExceptionHandler(InvalidDeleteComponentException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDeleteComponentException(InvalidDeleteComponentException ex, HttpServletRequest request) {
        return componentErrors.handleInvalidDeleteComponentException(ex, request);
    }

    @ExceptionHandler(InvalidDemandException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDemandException(InvalidDemandException ex, HttpServletRequest request) {
        return demandErrors.handleInvalidDemandException(ex, request);
    }

    @ExceptionHandler(MailSendingException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleMailSendingException(MailSendingException ex, HttpServletRequest request) {
        return mailErrors.handleMailSendingException(ex, request);
    }

    @ExceptionHandler(MarketDataUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(MarketDataUnavailableException ex, HttpServletRequest request) {
        return marketErrors.handleUnavailable(ex, request);
    }

    @ExceptionHandler(MarketSnapshotAwaitingException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleAwaiting(MarketSnapshotAwaitingException ex, HttpServletRequest request) {
        return marketErrors.handleAwaiting(ex, request);
    }

    @ExceptionHandler(InsightsDisabledException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleDisabled(InsightsDisabledException ex, HttpServletRequest request) {
        return marketErrors.handleDisabled(ex, request);
    }

    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleOrderNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        return orderErrors.handleOrderNotFound(ex, request);
    }

    @ExceptionHandler(UserAccessDeniedException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUserAccessDenied(UserAccessDeniedException ex, HttpServletRequest request) {
        return userErrors.buildErrorResponse(HttpStatus.FORBIDDEN, ex.getMessage(), request.getRequestURI(), "ACCESS_DENIED");
    }

    @ExceptionHandler(UnauthorizedOrderOperationException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnauthorizedOrderOperation(UnauthorizedOrderOperationException ex, HttpServletRequest request) {
        return orderErrors.handleUnauthorizedOrderOperation(ex, request);
    }

    @ExceptionHandler(InvalidDeleteOrderException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidDeleteOrderException(InvalidDeleteOrderException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidDeleteOrderException(ex, request);
    }

    @ExceptionHandler(InvalidOrderDateException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidOrderDateException(InvalidOrderDateException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidOrderDateException(ex, request);
    }

    @ExceptionHandler(InvalidUpdateOrderException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpdateOrderException(InvalidUpdateOrderException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidUpdateOrderException(ex, request);
    }

    @ExceptionHandler(ImmutableOrderException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleImmutableOrderException(ImmutableOrderException ex, HttpServletRequest request) {
        return orderErrors.handleImmutableOrderException(ex, request);
    }

    @ExceptionHandler(InsufficientComponentException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInsuficientComponentException(InsufficientComponentException ex, HttpServletRequest request) {
        return orderErrors.handleInsuficientComponentException(ex, request);
    }

    @ExceptionHandler(PdfGenerationException.class)
    public ResponseEntity<ExceptionHandlerResponse> handlePdfGenerationException(PdfGenerationException ex, HttpServletRequest request) {
        return orderErrors.handlePdfGenerationException(ex, request);
    }

    @ExceptionHandler(TemplateLoadException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleTemplateLoadException(TemplateLoadException ex, HttpServletRequest request) {
        return orderErrors.handleTemplateLoadException(ex, request);
    }

    @ExceptionHandler(TempFileException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleTempFileException(TempFileException ex, HttpServletRequest request) {
        return orderErrors.handleTempFileException(ex, request);
    }

    @ExceptionHandler(InvalidOrderTransitionException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidTransition(InvalidOrderTransitionException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidTransition(ex, request);
    }

    @ExceptionHandler(OrderConcurrentUpdateException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleConcurrentUpdate(OrderConcurrentUpdateException ex, HttpServletRequest request) {
        return orderErrors.handleConcurrentUpdate(ex, request);
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleOptimisticLock(ObjectOptimisticLockingFailureException ex, HttpServletRequest request) {
        return orderErrors.handleOptimisticLock(ex, request);
    }

    @ExceptionHandler(OrderBudgetEmptyException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleBudgetEmpty(OrderBudgetEmptyException ex, HttpServletRequest request) {
        return orderErrors.handleBudgetEmpty(ex, request);
    }

    @ExceptionHandler(OrderStatusPatchNotAllowedException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleStatusPatch(OrderStatusPatchNotAllowedException ex, HttpServletRequest request) {
        return orderErrors.handleStatusPatch(ex, request);
    }

    @ExceptionHandler(TrackingNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleTrackingNotFound(TrackingNotFoundException ex, HttpServletRequest request) {
        return orderErrors.handleTrackingNotFound(ex, request);
    }

    @ExceptionHandler(InvalidOrderPhotoException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidPhoto(InvalidOrderPhotoException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidPhoto(ex, request);
    }

    @ExceptionHandler(OrderPhotoLimitException.class)
    public ResponseEntity<ExceptionHandlerResponse> handlePhotoLimit(OrderPhotoLimitException ex, HttpServletRequest request) {
        return orderErrors.handlePhotoLimit(ex, request);
    }

    @ExceptionHandler(OrderPhotoNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handlePhotoNotFound(OrderPhotoNotFoundException ex, HttpServletRequest request) {
        return orderErrors.handlePhotoNotFound(ex, request);
    }

    @ExceptionHandler(InvalidLabelReadingException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidLabel(InvalidLabelReadingException ex, HttpServletRequest request) {
        return orderErrors.handleInvalidLabel(ex, request);
    }

    @ExceptionHandler(LabelReadingUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleLabelUnavailable(LabelReadingUnavailableException ex, HttpServletRequest request) {
        return orderErrors.handleLabelUnavailable(ex, request);
    }

    @ExceptionHandler(OrderItemNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleOrderItemNotFound(OrderItemNotFoundException ex, HttpServletRequest request) {
        return orderItemErrors.handleOrderItemNotFound(ex, request);
    }

    @ExceptionHandler(InvalidOrderItemException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidOrderItem(InvalidOrderItemException ex, HttpServletRequest request) {
        return orderItemErrors.handleInvalidOrderItem(ex, request);
    }

    @ExceptionHandler(InvalidStockImportException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalid(InvalidStockImportException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleInvalid(ex, request);
    }

    @ExceptionHandler(StockImportValidationException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleValidation(StockImportValidationException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleValidation(ex, request);
    }

    @ExceptionHandler(StockImportNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleNotFound(StockImportNotFoundException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleNotFound(ex, request);
    }

    @ExceptionHandler(StockImportInvalidStateException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleState(StockImportInvalidStateException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleState(ex, request);
    }

    @ExceptionHandler(StockImportComponentNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleComponent(StockImportComponentNotFoundException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleComponent(ex, request);
    }

    @ExceptionHandler(StockImportUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(StockImportUnavailableException ex, HttpServletRequest request) {
        if (!(handles(request, StockImportController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return stockImportErrors.handleUnavailable(ex, request);
    }

    @ExceptionHandler(InvalidUploadException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUpload(InvalidUploadException ex, HttpServletRequest request) {
        return storageErrors.handleInvalidUpload(ex, request);
    }

    @ExceptionHandler(StorageUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(StorageUnavailableException ex, HttpServletRequest request) {
        return storageErrors.handleUnavailable(ex, request);
    }

    @ExceptionHandler(InvalidTicketException.class)
    public ResponseEntity<ExceptionHandlerResponse> invalid(InvalidTicketException ex, HttpServletRequest request) {
        if (!(handles(request, TicketController.class) || handles(request, TicketAdminController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return ticketErrors.invalid(ex, request);
    }

    @ExceptionHandler(TicketNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> missing(TicketNotFoundException ex, HttpServletRequest request) {
        if (!(handles(request, TicketController.class) || handles(request, TicketAdminController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return ticketErrors.missing(ex, request);
    }

    @ExceptionHandler(DeliveryStateConflictException.class)
    public ResponseEntity<ExceptionHandlerResponse> conflict(DeliveryStateConflictException ex, HttpServletRequest request) {
        if (!(handles(request, TicketController.class) || handles(request, TicketAdminController.class))) {
            return handleUnexpectedException(ex, request);
        }
        return ticketErrors.conflict(ex, request);
    }

    @ExceptionHandler(TranscriptionUnavailableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnavailable(TranscriptionUnavailableException ex, HttpServletRequest request) {
        return transcriptionErrors.handleUnavailable(ex, request);
    }

    @ExceptionHandler(InvalidTranscriptionException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalid(InvalidTranscriptionException ex, HttpServletRequest request) {
        return transcriptionErrors.handleInvalid(ex, request);
    }

    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleMissingPart(MissingServletRequestPartException ex, HttpServletRequest request) {
        return transcriptionErrors.handleMissingPart(ex, request);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleTooLarge(MaxUploadSizeExceededException ex, HttpServletRequest request) {
        return transcriptionErrors.handleTooLarge(ex, request);
    }

    @ExceptionHandler(InvalidUserException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidUser(InvalidUserException ex, HttpServletRequest request) {
        return userErrors.handleInvalidUser(ex, request);
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUserNotFound(UserNotFoundException ex, HttpServletRequest request) {
        return userErrors.handleUserNotFound(ex, request);
    }

    @ExceptionHandler(InvalidPasswordResetException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleInvalidPasswordResetException(InvalidPasswordResetException ex, HttpServletRequest request) {
        return userErrors.handleInvalidPasswordResetException(ex, request);
    }

    @ExceptionHandler(InsightPayloadUnreadableException.class)
    public ResponseEntity<ExceptionHandlerResponse> handleUnreadableInsight(InsightPayloadUnreadableException ex,
                                                                           HttpServletRequest request) {
        return marketErrors.handleUnreadable(ex, request);
    }
}
