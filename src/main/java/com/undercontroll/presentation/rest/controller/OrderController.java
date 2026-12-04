package com.undercontroll.presentation.rest.controller;

import com.undercontroll.presentation.rest.request.order.CreateOrderRequest;
import com.undercontroll.presentation.rest.response.order.GetAllOrdersResponse;
import com.undercontroll.presentation.rest.response.order.GetOrderByIdResponse;
import com.undercontroll.presentation.rest.response.order.OrderEnrichedDto;
import com.undercontroll.presentation.rest.request.order.UpdateOrderRequest;
import com.undercontroll.presentation.rest.mapper.OrderDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import com.undercontroll.domain.exception.OrderStatusPatchNotAllowedException;
import org.springframework.web.bind.annotation.RestController;
import com.undercontroll.application.port.in.order.DeleteOrderUseCase;
import com.undercontroll.application.port.in.order.GetOrdersUseCase;
import com.undercontroll.application.port.in.order.CreateOrderUseCase;
import com.undercontroll.application.port.in.order.GetOrderByIdUseCase;
import com.undercontroll.application.port.in.order.UpdateOrderUseCase;
import com.undercontroll.application.port.in.order.ExportOrderUseCase;

@RestController
@RequiredArgsConstructor
public class OrderController implements OrderApi {

    private final CreateOrderUseCase createOrderPort;
    private final UpdateOrderUseCase updateOrderPort;
    private final GetOrdersUseCase getOrdersPort;
    private final GetOrderByIdUseCase getOrderByIdPort;
    private final DeleteOrderUseCase deleteOrderPort;
    private final ExportOrderUseCase exportOrderPort;
    private final OrderDtoMapper mapper;

    @Override
    public ResponseEntity<OrderEnrichedDto> createOrder(CreateOrderRequest request) {
        return ResponseEntity.status(201).body(mapper.toDto(createOrderPort.execute(mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<OrderEnrichedDto> updateOrder(Integer orderId, UpdateOrderRequest request) {
        if (request != null && request.status() != null) {
            throw new OrderStatusPatchNotAllowedException();
        }
        return ResponseEntity.ok(mapper.toDto(updateOrderPort.execute(orderId, mapper.toInput(request))));
    }

    @Override
    public ResponseEntity<GetAllOrdersResponse> getOrders(Integer userId, Integer page, Integer size) {
        return ResponseEntity.ok(mapper.toResponse(getOrdersPort.execute(userId, page, size)));
    }

    @Override
    public ResponseEntity<GetOrderByIdResponse> getOrderById(Integer orderId) {
        return getOrderByIdPort.execute(orderId)
                .map(order -> new GetOrderByIdResponse(mapper.toDto(order)))
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deleteOrder(Integer orderId) {
        deleteOrderPort.execute(orderId);
        return ResponseEntity.noContent().build();
    }

    @Override
    public ResponseEntity<byte[]> exportOrder(Integer orderId) {
        byte[] pdfData = exportOrderPort.execute(orderId);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"report.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfData);
    }
}
