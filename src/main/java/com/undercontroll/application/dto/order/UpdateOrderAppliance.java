package com.undercontroll.application.dto.order;

public record UpdateOrderAppliance(
        Integer id,
        String type,
        String brand,
        String model,
        String volt,
        String series,
        Double laborValue
) {
}
