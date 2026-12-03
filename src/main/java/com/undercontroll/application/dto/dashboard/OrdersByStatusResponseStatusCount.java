package com.undercontroll.application.dto.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;

public record OrdersByStatusResponseStatusCount(
        OrderStatus status,
        Long count
) {
}
