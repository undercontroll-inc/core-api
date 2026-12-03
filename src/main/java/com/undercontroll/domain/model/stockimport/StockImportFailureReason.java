package com.undercontroll.domain.model.stockimport;



public enum StockImportFailureReason {
    UNREADABLE,
    NOT_AN_INVOICE,
    INVALID_XML,
    AI_UNAVAILABLE,
    TIMEOUT
}
