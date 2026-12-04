package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.OrderOutput;
import com.undercontroll.application.dto.order.TransitionOrderCommand;

public interface TransitionOrderUseCase {

    OrderOutput execute(TransitionOrderCommand input);

}
