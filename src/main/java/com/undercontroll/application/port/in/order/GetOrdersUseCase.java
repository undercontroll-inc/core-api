package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.GetOrdersResult;

public interface GetOrdersUseCase {

    GetOrdersResult execute(Integer userId, Integer page, Integer size);

}
