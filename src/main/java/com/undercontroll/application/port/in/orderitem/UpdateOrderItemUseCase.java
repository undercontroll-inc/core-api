package com.undercontroll.application.port.in.orderitem;

import com.undercontroll.application.dto.orderitem.UpdateOrderItemCommand;

public interface UpdateOrderItemUseCase {

    void execute(Integer orderId, Integer orderItemId, UpdateOrderItemCommand input);

}
