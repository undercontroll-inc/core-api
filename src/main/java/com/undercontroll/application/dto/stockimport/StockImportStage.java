package com.undercontroll.application.dto.stockimport;

public enum StockImportStage {
    RECEIVED,
    EXTRACTING,
    MATCHING;

    public static StockImportStage fromDomain(com.undercontroll.domain.model.stockimport.StockImportStage value) {
        return value == null ? null : valueOf(value.name());
    }
}
