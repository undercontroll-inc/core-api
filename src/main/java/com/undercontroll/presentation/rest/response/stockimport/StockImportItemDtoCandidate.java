package com.undercontroll.presentation.rest.response.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Candidate")
public record StockImportItemDtoCandidate(
        Integer componentId,
        String name,
        String brand,
        @Schema(description = "Stock quantity when the invoice was matched") Long currentQuantity,
        Double price,
        double score
) {
}
