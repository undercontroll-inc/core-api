package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.request.order.BudgetDecisionRequest;
import com.undercontroll.application.dto.order.DecideOrderBudgetCommand;
import com.undercontroll.presentation.rest.response.order.LabelReadingResponse;
import com.undercontroll.presentation.rest.response.order.OrderEnrichedDto;
import com.undercontroll.presentation.rest.response.order.OrderLookupResponse;
import com.undercontroll.presentation.rest.response.order.OrderPhotoDto;
import com.undercontroll.presentation.rest.request.order.PhotoUploadRequest;
import com.undercontroll.application.dto.order.RequestOrderPhotoUploadCommand;
import com.undercontroll.presentation.rest.response.order.SendBudgetResponse;
import com.undercontroll.presentation.rest.response.order.TrackingLinkResponse;
import com.undercontroll.application.dto.order.TransitionOrderCommand;
import com.undercontroll.presentation.rest.request.order.TransitionOrderRequest;
import com.undercontroll.presentation.rest.request.storage.UploadReference;
import com.undercontroll.presentation.rest.request.storage.UploadRequest;
import com.undercontroll.presentation.rest.response.storage.UploadTicketDto;
import com.undercontroll.presentation.rest.mapper.OrderDtoMapper;
import com.undercontroll.presentation.rest.mapper.UploadDtoMapper;
import com.undercontroll.application.port.in.order.CompleteOrderPhotoUploadUseCase;
import com.undercontroll.application.port.in.order.CreateTrackingLinkUseCase;
import com.undercontroll.application.port.in.order.DecideOrderBudgetUseCase;
import com.undercontroll.application.port.in.order.DeleteOrderPhotoUseCase;
import com.undercontroll.application.port.in.order.ListOrderPhotosUseCase;
import com.undercontroll.application.port.in.order.LookupOrderByTokenUseCase;
import com.undercontroll.application.port.in.order.ReadApplianceLabelUseCase;
import com.undercontroll.application.port.in.order.RequestLabelUploadUseCase;
import com.undercontroll.application.port.in.order.RequestOrderPhotoUploadUseCase;
import com.undercontroll.application.port.in.order.SendOrderBudgetUseCase;
import com.undercontroll.application.port.in.order.TransitionOrderUseCase;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class OrderLifecycleController implements OrderLifecycleApi {

    private final TransitionOrderUseCase transitionOrderPort;
    private final SendOrderBudgetUseCase sendOrderBudgetPort;
    private final DecideOrderBudgetUseCase decideOrderBudgetPort;
    private final CreateTrackingLinkUseCase createTrackingLinkPort;
    private final LookupOrderByTokenUseCase lookupOrderByTokenPort;
    private final ReadApplianceLabelUseCase readApplianceLabelPort;
    private final RequestOrderPhotoUploadUseCase requestOrderPhotoUploadPort;
    private final CompleteOrderPhotoUploadUseCase completeOrderPhotoUploadPort;
    private final RequestLabelUploadUseCase requestLabelUploadPort;
    private final UploadDtoMapper uploadMapper;
    private final ListOrderPhotosUseCase listOrderPhotosPort;
    private final DeleteOrderPhotoUseCase deleteOrderPhotoPort;
    private final OrderDtoMapper mapper;

    @Override
    public ResponseEntity<OrderEnrichedDto> transition(Integer orderId, TransitionOrderRequest request) {
        TransitionOrderRequest body = request == null ? new TransitionOrderRequest(null, null, null) : request;
        return ResponseEntity.ok(mapper.toDto(transitionOrderPort.execute(
                new TransitionOrderCommand(orderId, body.to(), body.outcome(), body.note()))));
    }

    @Override
    public ResponseEntity<SendBudgetResponse> sendBudget(Integer orderId) {
        return ResponseEntity.ok(mapper.toResponse(sendOrderBudgetPort.execute(orderId)));
    }

    @Override
    public ResponseEntity<OrderEnrichedDto> decideBudget(Integer orderId, BudgetDecisionRequest request) {
        BudgetDecisionRequest body = request == null ? new BudgetDecisionRequest(null, null) : request;
        return ResponseEntity.ok(mapper.toDto(decideOrderBudgetPort.execute(
                new DecideOrderBudgetCommand(orderId, body.decision(), body.note()))));
    }

    @Override
    public ResponseEntity<TrackingLinkResponse> trackingLink(Integer orderId) {
        return ResponseEntity.ok(mapper.toResponse(createTrackingLinkPort.execute(orderId)));
    }

    @Override
    public ResponseEntity<OrderLookupResponse> lookup(String token) {
        return ResponseEntity.ok(new OrderLookupResponse(lookupOrderByTokenPort.execute(token)));
    }

    @Override
    public ResponseEntity<UploadTicketDto> requestLabelUpload(UploadRequest request) {
        UploadRequest body = request == null ? new UploadRequest(null, null, null) : request;
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(uploadMapper.toDto(requestLabelUploadPort.execute(body.contentType(), body.sizeBytes())));
    }

    @Override
    public ResponseEntity<LabelReadingResponse> readLabel(UploadReference request) {
        return ResponseEntity.ok(mapper.toResponse(readApplianceLabelPort.execute(request == null ? null : request.uploadId())));
    }

    @Override
    public ResponseEntity<UploadTicketDto> requestPhotoUpload(Integer orderId, PhotoUploadRequest request) {
        PhotoUploadRequest body = request == null ? new PhotoUploadRequest(null, null, null) : request;
        return ResponseEntity.status(HttpStatus.CREATED).body(uploadMapper.toDto(requestOrderPhotoUploadPort.execute(
                new RequestOrderPhotoUploadCommand(orderId, body.kind(), body.contentType(), body.sizeBytes()))));
    }

    @Override
    public ResponseEntity<OrderPhotoDto> completePhotoUpload(Integer orderId, UUID uploadId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(mapper.toDto(completeOrderPhotoUploadPort.execute(orderId, uploadId)));
    }

    @Override
    public ResponseEntity<List<OrderPhotoDto>> listPhotos(Integer orderId) {
        return ResponseEntity.ok(listOrderPhotosPort.execute(orderId).stream().map(mapper::toDto).toList());
    }

    @Override
    public ResponseEntity<Void> deletePhoto(Integer orderId, Long photoId) {
        deleteOrderPhotoPort.execute(orderId, photoId);
        return ResponseEntity.noContent().build();
    }
}
