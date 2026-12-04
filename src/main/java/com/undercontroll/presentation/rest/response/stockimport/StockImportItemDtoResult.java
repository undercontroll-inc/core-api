package com.undercontroll.presentation.rest.response.stockimport;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "Result")
public record StockImportItemDtoResult(Integer componentId, boolean created, long previousQuantity, long newQuantity) {
}
