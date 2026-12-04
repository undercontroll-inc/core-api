package com.undercontroll.application.usecase.orderitem;

import com.undercontroll.application.port.in.orderitem.GetOrderItemsUseCase;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetOrderItemsService implements GetOrderItemsUseCase {

    private final OrderRepository orderGateway;

    @Override
    public List<OrderItemOutput> execute(Integer orderId) {
        Order order = orderGateway.findDetailById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        return order.getOrderItems() == null
                ? List.of()
                : order.getOrderItems().stream().map(OrderItemOutput::from).toList();
    }
}
