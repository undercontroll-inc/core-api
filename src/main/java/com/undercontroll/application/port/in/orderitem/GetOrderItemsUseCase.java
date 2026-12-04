package com.undercontroll.application.port.in.orderitem;

import java.util.List;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;

public interface GetOrderItemsUseCase {
    List<OrderItemOutput> execute(Integer orderId);
}
