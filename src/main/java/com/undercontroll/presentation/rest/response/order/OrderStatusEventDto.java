package com.undercontroll.presentation.rest.response.order;

import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;

public record OrderStatusEventDto(
        OrderStatus from,
        OrderStatus to,
        OrderOutcome outcome,
        OrderActor actor,
        String note,
        Instant createdAt
) {
}
