package com.undercontroll.domain.model.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;

public record StatusCount(OrderStatus status, Long count) {
}
