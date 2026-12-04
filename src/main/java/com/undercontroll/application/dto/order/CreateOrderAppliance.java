package com.undercontroll.application.dto.order;

public record CreateOrderAppliance(
        String type,
        String brand,
        String model,
        String voltage,
        String serial,
        Double laborValue
) {
}
