package com.undercontroll.application.usecase.order;

import com.undercontroll.application.port.in.order.DeleteOrderUseCase;
import com.undercontroll.domain.model.order.Order;
import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.domain.exception.InvalidDeleteOrderException;
import com.undercontroll.domain.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DeleteOrderService implements DeleteOrderUseCase {

    private final OrderRepository orderGateway;

    @Override
    @CacheEvict(value = {"orders", "ordersByUser", "order", "orderParts", "dashboardMetrics"}, allEntries = true)
    public void execute(Integer orderId) {
        log.info("Deleting order with id {}", orderId);
        validateDeleteOrder(orderId);

        Order order = orderGateway.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Could not found the order"));

        orderGateway.deleteById(order.getId());
        log.info("Order {} deleted successfully", orderId);
    }

    private void validateDeleteOrder(Integer orderId) {
        if (orderId == null || orderId <= 0) {
            throw new InvalidDeleteOrderException("Order ID cannot be null or less than or equal to 0");
        }
    }
}
