package com.undercontroll.application.dto.stockimport;

public enum StockImportMatchType {
    ALIAS,
    FUZZY,
    NONE;

    public static StockImportMatchType fromDomain(com.undercontroll.domain.model.stockimport.StockImportMatchType value) {
        return value == null ? null : valueOf(value.name());
    }
}
