package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.order.OrderActor;
import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import java.time.Instant;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class OrderStatusEventJpaEntityBuilder {
    private Long id;
    private Integer orderId;
    private OrderStatus fromStatus;
    private OrderStatus toStatus;
    private OrderOutcome outcome;
    private OrderActor actor;
    private String note;
    private Instant createdAt;

    OrderStatusEventJpaEntityBuilder() {}

    public OrderStatusEventJpaEntity build() {
        return new OrderStatusEventJpaEntity(
                id,
                orderId,
                fromStatus,
                toStatus,
                outcome,
                actor,
                note,
                createdAt);
    }
}
