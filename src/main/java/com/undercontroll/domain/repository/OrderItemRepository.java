package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.order.OrderItem;
import java.util.List;
import java.util.Optional;

public interface OrderItemRepository {

    OrderItem save(OrderItem orderItem);

    void deleteById(Integer id);

    Optional<OrderItem> findById(Integer id);

    List<OrderItem> findAll();

}
