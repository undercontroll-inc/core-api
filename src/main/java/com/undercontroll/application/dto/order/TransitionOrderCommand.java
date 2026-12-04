package com.undercontroll.application.dto.order;




public record TransitionOrderCommand(Integer orderId, OrderStatus to, OrderOutcome outcome, String note) {
}
