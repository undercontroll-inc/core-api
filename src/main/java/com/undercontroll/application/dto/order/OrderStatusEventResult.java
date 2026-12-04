package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.OrderStatusEvent;
import java.time.Instant;

public record OrderStatusEventResult(Long id, Integer orderId, OrderStatus from, OrderStatus to,
        OrderOutcome outcome, OrderActor actor, String note, Instant createdAt) {
    public static OrderStatusEventResult fromDomain(OrderStatusEvent event) {
        return new OrderStatusEventResult(event.id(), event.orderId(), OrderStatus.fromDomain(event.from()),
                OrderStatus.fromDomain(event.to()), OrderOutcome.fromDomain(event.outcome()),
                OrderActor.fromDomain(event.actor()), event.note(), event.createdAt());
    }
}
