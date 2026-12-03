package com.undercontroll.application.port.in.orderitem;



public interface DeleteOrderItemUseCase {
    void execute(Integer orderId, Integer orderItemId);
}
