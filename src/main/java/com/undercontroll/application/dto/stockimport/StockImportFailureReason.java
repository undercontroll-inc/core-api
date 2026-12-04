package com.undercontroll.application.dto.stockimport;

public enum StockImportFailureReason {
    UNREADABLE,
    NOT_AN_INVOICE,
    INVALID_XML,
    AI_UNAVAILABLE,
    TIMEOUT;

    public static StockImportFailureReason fromDomain(com.undercontroll.domain.model.stockimport.StockImportFailureReason value) {
        return value == null ? null : valueOf(value.name());
    }
}
