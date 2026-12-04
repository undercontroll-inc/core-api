package com.undercontroll.application.dto.stockimport;

public enum StockImportStatus {
    PROCESSING,
    READY,
    FAILED,
    CONFIRMED,
    CANCELED;

    public static StockImportStatus fromDomain(com.undercontroll.domain.model.stockimport.StockImportStatus value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.stockimport.StockImportStatus toDomain() {
        return com.undercontroll.domain.model.stockimport.StockImportStatus.valueOf(name());
    }
}
