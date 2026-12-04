package com.undercontroll.application.dto.order;



public record DecideOrderBudgetCommand(Integer orderId, ApprovalDecision decision, String note) {
}
