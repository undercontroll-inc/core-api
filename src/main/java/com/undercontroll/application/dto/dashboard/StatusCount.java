package com.undercontroll.application.dto.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;

public record StatusCount(OrderStatus status, Long count) {
}
