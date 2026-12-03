package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.order.ApprovalDecision;
import com.undercontroll.application.dto.order.OrderOutput;

public interface DecideOrderBudgetUseCase {

    OrderOutput execute(Input input);

    record Input(Integer orderId, ApprovalDecision decision, String note) {
    }
}
