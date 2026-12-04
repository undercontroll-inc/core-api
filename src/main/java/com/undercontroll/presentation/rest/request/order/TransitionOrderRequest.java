package com.undercontroll.presentation.rest.request.order;

import com.undercontroll.application.dto.order.OrderOutcome;
import com.undercontroll.application.dto.order.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;

public record TransitionOrderRequest(
        OrderStatus to,
        @Schema(description = "Only when moving to READY_FOR_PICKUP") OrderOutcome outcome,
        @Schema(description = "Up to 500 characters") String note
) {
}
