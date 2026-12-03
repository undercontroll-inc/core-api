package com.undercontroll.application.dto.orderitem;

public record CreateOrderItemCommand(
        String brand,
        String model,
        String type,
        String imageUrl,
        String volt,
        String series,
        Double laborValue
) {
}
