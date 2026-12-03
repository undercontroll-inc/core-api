package com.undercontroll.domain.usecase.order;

import com.undercontroll.domain.model.order.ApprovalDecision;

public interface DecideOrderBudgetPort {

    OrderOutput execute(Input input);

    record Input(Integer orderId, ApprovalDecision decision, String note) {
    }
}
