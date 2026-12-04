package com.undercontroll.application.dto.dashboard;

import com.undercontroll.application.dto.order.OrderStatus;

public record StatusCount(OrderStatus status, Long count) {
}
