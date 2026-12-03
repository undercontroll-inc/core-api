package com.undercontroll.presentation.rest.response.stockimport;



public record StockImportItemDtoResult(Integer componentId, boolean created, long previousQuantity, long newQuantity) {
}
