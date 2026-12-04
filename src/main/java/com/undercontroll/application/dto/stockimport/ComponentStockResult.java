package com.undercontroll.application.dto.stockimport;

public record ComponentStockResult(
        Integer componentId,
        boolean created,
        long previousQuantity,
        long newQuantity
) {
    public static ComponentStockResult fromDomain(com.undercontroll.domain.model.stockimport.ItemResult source) {
        if (source == null) return null;
        return new ComponentStockResult(
                source.componentId(),
                source.created(),
                source.previousQuantity(),
                source.newQuantity());
    }
}
