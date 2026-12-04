package com.undercontroll.application.usecase.transaction;

import com.undercontroll.domain.model.order.OrderItem;
import com.undercontroll.domain.repository.OrderItemRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class OrderItemTransactions implements OrderItemRepository {

    private final OrderItemRepository operations;

    public OrderItemTransactions(OrderItemRepository operations) {
        this.operations = operations;
    }

    @Override
    @Transactional
    public OrderItem save(OrderItem orderItem) {
        return operations.save(orderItem);
    }

    @Override
    public void deleteById(Integer id) {
        operations.deleteById(id);
    }

    @Override
    public Optional<OrderItem> findById(Integer id) {
        return operations.findById(id);
    }

    @Override
    public List<OrderItem> findAll() {
        return operations.findAll();
    }
}
