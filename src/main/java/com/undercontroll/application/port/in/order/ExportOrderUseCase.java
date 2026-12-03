package com.undercontroll.application.port.in.order;



public interface ExportOrderUseCase {
    byte[] execute(Integer orderId);
}
