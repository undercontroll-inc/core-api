package com.undercontroll.domain.usecase.order;

import com.undercontroll.domain.model.order.OrderOutcome;
import com.undercontroll.domain.model.order.OrderStatus;

public interface TransitionOrderPort {

    OrderOutput execute(Input input);

    record Input(Integer orderId, OrderStatus to, OrderOutcome outcome, String note) {
    }
}
