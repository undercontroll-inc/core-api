package com.undercontroll.application.dto.insights;


public record RisingProductView(
        String name,
        String brand,
        String model,
        String category,
        Integer rank,
        Integer positionDelta,
        Double score,
        Double medianPrice,
        Integer validPriceCount,
        String confidence,
        Boolean servedByClient
) {
}
