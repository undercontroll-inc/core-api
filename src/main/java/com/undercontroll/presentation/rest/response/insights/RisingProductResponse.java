package com.undercontroll.presentation.rest.response.insights;

import io.swagger.v3.oas.annotations.media.Schema;

public record RisingProductResponse(
        String name,
        String brand,
        String model,
        String category,
        Integer rank,
        Integer positionDelta,
        Double score,
        @Schema(description = "Median listed price; null when fewer than three valid prices were observed")
        Double medianPrice,
        @Schema(description = "Number of observed offers with a valid price behind the median")
        Integer validPriceCount,
        String confidence,
        Boolean servedByClient
) {
}
