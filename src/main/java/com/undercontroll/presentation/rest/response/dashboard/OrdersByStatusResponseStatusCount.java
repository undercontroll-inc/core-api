package com.undercontroll.presentation.rest.response.dashboard;

import com.undercontroll.domain.model.order.OrderStatus;

public record OrdersByStatusResponseStatusCount(
        OrderStatus status,
        Long count
) {
}
