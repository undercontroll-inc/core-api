package com.undercontroll.presentation.rest.response.dashboard;

import io.swagger.v3.oas.annotations.media.Schema;

import com.undercontroll.domain.model.order.OrderStatus;

@Schema(name = "StatusCount")
public record OrdersByStatusResponseStatusCount(
        OrderStatus status,
        Long count
) {
}
