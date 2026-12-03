package com.undercontroll.domain.model;

import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;

public record OrderStatusEvent(
        Long id,
        Integer orderId,
        OrderStatus from,
        OrderStatus to,
        OrderOutcome outcome,
        OrderActor actor,
        String note,
        Instant createdAt
) {
}
