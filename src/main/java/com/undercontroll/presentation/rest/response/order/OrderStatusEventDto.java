package com.undercontroll.presentation.rest.response.order;

import com.undercontroll.application.dto.order.OrderActor;
import com.undercontroll.application.dto.order.OrderOutcome;
import com.undercontroll.application.dto.order.OrderStatus;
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
