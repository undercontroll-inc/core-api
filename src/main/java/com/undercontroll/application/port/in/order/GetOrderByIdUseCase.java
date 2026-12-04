package com.undercontroll.application.port.in.order;

import java.util.Optional;
import com.undercontroll.application.dto.order.OrderOutput;

public interface GetOrderByIdUseCase {
    Optional<OrderOutput> execute(Integer orderId);
}
