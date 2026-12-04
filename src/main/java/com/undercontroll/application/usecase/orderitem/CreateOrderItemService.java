package com.undercontroll.application.usecase.orderitem;

import com.undercontroll.application.dto.orderitem.CreateOrderItemCommand;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.application.port.in.orderitem.CreateOrderItemUseCase;
import com.undercontroll.domain.exception.InvalidOrderItemException;
import com.undercontroll.domain.exception.OrderNotFoundException;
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
public class CreateOrderItemService implements CreateOrderItemUseCase {

    private final OrderItemRepository orderItemGateway;
    private final OrderRepository orderGateway;

    @Override
    public OrderItemOutput execute(Integer orderId, CreateOrderItemCommand request) {
        validateCreateOrderItemRequest(request);

        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        OrderItem savedItem = orderItemGateway.save(toDomain(request));
        order.addOrderItem(savedItem);
        orderGateway.save(order);
        log.info("Order item created orderId={} itemId={}", orderId, savedItem.getId());
        return OrderItemOutput.from(savedItem);
    }

    private OrderItem toDomain(CreateOrderItemCommand request) {
        return OrderItem.builder()
                .brand(request.brand())
                .model(request.model())
                .type(request.type())
                .imageUrl(request.imageUrl())
                .volt(request.volt())
                .series(request.series())
                .laborValue(request.laborValue())
                .build();
    }

    private void validateCreateOrderItemRequest(CreateOrderItemCommand request) {
        if (request.laborValue() != null && request.laborValue() < 0) {
            throw new InvalidOrderItemException("Order item labor cannot be negative");
        }
    }
}
