package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;

public record TransitionOrderCommand(Integer orderId, OrderStatus to, OrderOutcome outcome, String note) {
}
