package com.undercontroll.application.usecase.orderitem;

import com.undercontroll.application.dto.orderitem.UpdateOrderItemCommand;
import com.undercontroll.application.port.in.orderitem.UpdateOrderItemUseCase;
import com.undercontroll.domain.exception.InvalidOrderItemException;
import com.undercontroll.domain.exception.OrderItemNotFoundException;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.repository.OrderItemRepository;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UpdateOrderItemService implements UpdateOrderItemUseCase {

    private final OrderItemRepository orderItemGateway;
    private final OrderRepository orderGateway;

    @Override
    public void execute(Integer orderId, Integer orderItemId, UpdateOrderItemCommand request) {
        if (orderItemId == null) {
            throw new InvalidOrderItemException("Order item ID cannot be null for update");
        }
        if (request.labor() != null && request.labor() < 0) {
            throw new InvalidOrderItemException("Order item labor cannot be negative");
        }

        requireItemBelongsToOrder(orderId, orderItemId);

        OrderItem orderFound = orderItemGateway.findById(orderItemId)
                .orElseThrow(() -> new OrderItemNotFoundException(
                        "Could not find the order item for update with id: %s".formatted(orderItemId)
                ));

        if (request.imageUrl() != null) {
            orderFound.setImageUrl(request.imageUrl());
        }
        if (request.volt() != null) {
            orderFound.setVolt(request.volt());
        }
        if (request.series() != null) {
            orderFound.setSeries(request.series());
        }
        if (request.completedAt() != null) {
            orderFound.setCompletedAt(request.completedAt());
        }
        if (request.labor() != null) {
            orderFound.setLaborValue(request.labor());
        }
        if (request.type() != null) {
            orderFound.setType(request.type());
        }
        if (request.brand() != null) {
            orderFound.setBrand(request.brand());
        }
        if (request.model() != null) {
            orderFound.setModel(request.model());
        }

        orderItemGateway.save(orderFound);
        log.info("Order item updated orderId={} itemId={}", orderId, orderItemId);
    }

    private void requireItemBelongsToOrder(Integer orderId, Integer orderItemId) {
        Order order = orderGateway.findOrderByOrderItemId(orderItemId)
                .orElseThrow(() -> new OrderItemNotFoundException(
                        "Could not find the order item with id: %s".formatted(orderItemId)
                ));
        if (!orderId.equals(order.getId())) {
            throw new OrderItemNotFoundException(
                    "Order item %s does not belong to order %s".formatted(orderItemId, orderId)
            );
        }
    }
}
