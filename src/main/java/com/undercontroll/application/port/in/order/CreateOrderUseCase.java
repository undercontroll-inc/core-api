package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.CreateOrderCommand;
import com.undercontroll.application.dto.order.OrderOutput;

public interface CreateOrderUseCase {

    OrderOutput execute(CreateOrderCommand input);

}
