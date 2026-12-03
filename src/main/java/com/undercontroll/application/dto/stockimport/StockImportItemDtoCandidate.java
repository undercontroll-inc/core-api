package com.undercontroll.application.dto.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;

public record StockImportItemDtoCandidate(
        Integer componentId,
        String name,
        String brand,
        @Schema(description = "Stock quantity when the invoice was matched") Long currentQuantity,
        Double price,
        double score
) {
}
