package com.undercontroll.application.dto.stockimport;

import java.math.BigDecimal;

public record ReviewStockImportLineCommand(
        Long id,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        StockImportItemAction action,
        Integer componentId,
        boolean updatePrice,
        NewComponentCommand newComponent
) {
    public com.undercontroll.domain.model.stockimport.StockImportReviewItem toDomain() {
        return new com.undercontroll.domain.model.stockimport.StockImportReviewItem(
                id,
                description,
                quantity,
                unit,
                unitPrice,
                action == null ? null : action.toDomain(),
                componentId,
                updatePrice,
                newComponent == null ? null : newComponent.toDomain());
    }
}
