package com.undercontroll.domain.model.event;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.domain.model.order.OrderActor;
import java.time.Instant;

public record OrderBudgetDecidedEvent(
        Integer orderId,
        ApprovalDecision decision,
        OrderActor actor,
        Double budgetTotal,
        Instant occurredAt
) {
}
