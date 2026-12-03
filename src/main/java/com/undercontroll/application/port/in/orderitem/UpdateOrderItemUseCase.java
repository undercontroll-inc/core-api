package com.undercontroll.application.port.in.orderitem;

import java.time.LocalDateTime;

public interface UpdateOrderItemUseCase {

    void execute(Integer orderId, Integer orderItemId, Input input);

    record Input(
            String imageUrl,
            Double labor,
            String volt,
            String series,
            String type,
            String brand,
            String model,
            LocalDateTime completedAt
    ) {
    }
}
