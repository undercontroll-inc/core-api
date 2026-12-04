package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.SendOrderBudgetResult;

public interface SendOrderBudgetUseCase {

    SendOrderBudgetResult execute(Integer orderId);

}
