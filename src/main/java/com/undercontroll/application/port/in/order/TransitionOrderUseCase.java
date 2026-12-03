package com.undercontroll.application.port.in.order;

import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;
import com.undercontroll.application.dto.order.OrderOutput;

public interface TransitionOrderUseCase {

    OrderOutput execute(Input input);

    record Input(Integer orderId, OrderStatus to, OrderOutcome outcome, String note) {
    }
}
