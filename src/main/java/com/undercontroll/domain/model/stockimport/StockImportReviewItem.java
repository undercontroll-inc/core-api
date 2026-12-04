package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;

public record StockImportReviewItem(
        Long id,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        StockImportItemAction action,
        Integer componentId,
        boolean updatePrice,
        NewComponentSpec newComponent
) {
}
