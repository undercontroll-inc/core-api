package com.undercontroll.application.dto.stockimport;

public enum StockImportSourceType {
    IMAGE,
    PDF,
    NFE_XML;

    public static StockImportSourceType fromDomain(com.undercontroll.domain.model.stockimport.StockImportSourceType value) {
        return value == null ? null : valueOf(value.name());
    }
}
