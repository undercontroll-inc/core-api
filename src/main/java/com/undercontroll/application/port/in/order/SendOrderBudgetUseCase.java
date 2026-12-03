package com.undercontroll.application.port.in.order;

import com.undercontroll.application.dto.order.OrderOutput;

public interface SendOrderBudgetUseCase {

    Output execute(Integer orderId);

    record Output(String trackingUrl, String whatsappText, OrderOutput order) {
    }
}
