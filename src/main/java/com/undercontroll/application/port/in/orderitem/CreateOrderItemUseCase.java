package com.undercontroll.application.port.in.orderitem;

import com.undercontroll.application.dto.orderitem.CreateOrderItemCommand;
import com.undercontroll.application.dto.orderitem.OrderItemOutput;

public interface CreateOrderItemUseCase {

    OrderItemOutput execute(Integer orderId, CreateOrderItemCommand input);

}
