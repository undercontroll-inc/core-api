package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.OrderStatusEvent;
import com.undercontroll.domain.repository.OrderStatusEventRepository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

public class OrderStatusEventTransactions implements OrderStatusEventRepository {

    private final OrderStatusEventRepository operations;

    public OrderStatusEventTransactions(OrderStatusEventRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public OrderStatusEvent save(OrderStatusEvent event) {
        return operations.save(event);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderStatusEvent> findByOrderId(Integer orderId) {
        return operations.findByOrderId(orderId);
    }
}
