package com.undercontroll.domain.repository;

import com.undercontroll.domain.model.OrderStatusEvent;
import java.util.List;

public interface OrderStatusEventRepository {

    OrderStatusEvent save(OrderStatusEvent event);

    List<OrderStatusEvent> findByOrderId(Integer orderId);
}
