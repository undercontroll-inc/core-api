package com.undercontroll.application.port.in.orderitem;

import java.util.Optional;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;

public interface GetOrderItemByIdUseCase {
    Optional<OrderItemOutput> execute(Integer orderId, Integer orderItemId);
}
