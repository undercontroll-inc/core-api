package com.undercontroll.application.dto.stockimport;

public record StockImportItemDtoResult(Integer componentId, boolean created, long previousQuantity, long newQuantity) {
}
