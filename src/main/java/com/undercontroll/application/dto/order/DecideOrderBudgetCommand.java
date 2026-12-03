package com.undercontroll.application.dto.order;

import com.undercontroll.domain.model.order.ApprovalDecision;

public record DecideOrderBudgetCommand(Integer orderId, ApprovalDecision decision, String note) {
}
