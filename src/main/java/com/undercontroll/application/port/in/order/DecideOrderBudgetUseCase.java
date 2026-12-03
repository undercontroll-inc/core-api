package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.DecideOrderBudgetCommand;
import com.undercontroll.application.dto.order.OrderOutput;

public interface DecideOrderBudgetUseCase {

    OrderOutput execute(DecideOrderBudgetCommand input);

}
