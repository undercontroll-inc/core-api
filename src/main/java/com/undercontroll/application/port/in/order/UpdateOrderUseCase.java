package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.UpdateOrderCommand;

public interface UpdateOrderUseCase {

    OrderOutput execute(Integer orderId, UpdateOrderCommand input);

}
