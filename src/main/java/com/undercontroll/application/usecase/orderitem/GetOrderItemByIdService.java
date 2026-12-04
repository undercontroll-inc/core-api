package com.undercontroll.application.usecase.orderitem;

import com.undercontroll.application.port.in.orderitem.GetOrderItemByIdUseCase;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.repository.OrderItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetOrderItemByIdService implements GetOrderItemByIdUseCase {

    private final OrderItemRepository orderItemGateway;
    private final OrderRepository orderGateway;

    @Override
    public Optional<OrderItemOutput> execute(Integer orderId, Integer orderItemId) {
        Optional<Order> owner = orderGateway.findOrderByOrderItemId(orderItemId);
        if (owner.isEmpty() || !orderId.equals(owner.get().getId())) {
            return Optional.empty();
        }
        return orderItemGateway.findById(orderItemId)
                .map(OrderItemOutput::from);
    }
}
