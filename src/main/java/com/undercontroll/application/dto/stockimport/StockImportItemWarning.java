package com.undercontroll.application.dto.stockimport;

public enum StockImportItemWarning {
    TOTAL_MISMATCH,
    LOW_CONFIDENCE,
    MISSING_UNIT_PRICE,
    NON_INTEGER_QUANTITY;

    public static StockImportItemWarning fromDomain(com.undercontroll.domain.model.stockimport.StockImportItemWarning value) {
        return value == null ? null : valueOf(value.name());
    }
}
