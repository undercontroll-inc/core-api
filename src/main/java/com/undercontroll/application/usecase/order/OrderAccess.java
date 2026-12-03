package com.undercontroll.application.usecase.order;

import com.undercontroll.domain.exception.OrderNotFoundException;
import com.undercontroll.application.port.out.CurrentUserAdminGateway;
import com.undercontroll.application.port.out.CurrentUserIdGateway;
import com.undercontroll.domain.repository.OrderRepository;
import com.undercontroll.domain.model.order.Order;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OrderAccess {

    private final OrderRepository orderGateway;
    private final CurrentUserIdGateway currentUserIdPort;
    private final CurrentUserAdminGateway currentUserAdminPort;

    public boolean administrator() {
        return currentUserAdminPort.isAdministrator();
    }

    public Optional<Order> findVisible(Integer orderId) {
        Optional<Order> order = orderGateway.findById(orderId);
        if (order.isEmpty() || administrator()) {
            return order;
        }
        Integer userId = currentUserIdPort.require();
        return order.filter(found -> found.getUser() != null && userId.equals(found.getUser().getId()));
    }

    public Order requireVisible(Integer orderId) {
        return findVisible(orderId).orElseThrow(() -> notFound(orderId));
    }

    public Order require(Integer orderId) {
        return orderGateway.findById(orderId).orElseThrow(() -> notFound(orderId));
    }

    static OrderNotFoundException notFound(Integer orderId) {
        return new OrderNotFoundException("Order " + orderId + " not found");
    }
}
