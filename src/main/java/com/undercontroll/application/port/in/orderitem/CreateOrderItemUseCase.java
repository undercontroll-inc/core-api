package com.undercontroll.application.port.in.orderitem;

import com.undercontroll.application.dto.orderitem.OrderItemOutput;

public interface CreateOrderItemUseCase {

    OrderItemOutput execute(Integer orderId, Input input);

    record Input(
            String brand,
            String model,
            String type,
            String imageUrl,
            String volt,
            String series,
            Double laborValue
    ) {
    }
}
