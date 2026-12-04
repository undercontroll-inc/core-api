package com.undercontroll.application.dto.stockimport;

public enum StockImportItemAction {
    ADD_TO_EXISTING,
    CREATE_NEW,
    IGNORE;

    public static StockImportItemAction fromDomain(com.undercontroll.domain.model.stockimport.StockImportItemAction value) {
        return value == null ? null : valueOf(value.name());
    }

    public com.undercontroll.domain.model.stockimport.StockImportItemAction toDomain() {
        return com.undercontroll.domain.model.stockimport.StockImportItemAction.valueOf(name());
    }
}
