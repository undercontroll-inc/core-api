package com.undercontroll.application.dto.stockimport;

public enum StockImportWarning {
    ITEMS_TOTAL_MISMATCH,
    POSSIBLE_DUPLICATE;

    public static StockImportWarning fromDomain(com.undercontroll.domain.model.stockimport.StockImportWarning value) {
        return value == null ? null : valueOf(value.name());
    }
}
