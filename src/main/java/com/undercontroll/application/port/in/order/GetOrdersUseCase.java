package com.undercontroll.application.port.in.order;

import java.util.List;
import com.undercontroll.application.dto.order.OrderOutput;

public interface GetOrdersUseCase {

    Output execute(Integer userId, Integer page, Integer size);

    record Output(List<OrderOutput> data, long totalElements, int totalPages, int page, int size) {
    }
}
