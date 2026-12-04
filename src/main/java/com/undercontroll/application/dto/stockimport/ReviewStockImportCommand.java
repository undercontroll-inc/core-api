package com.undercontroll.application.dto.stockimport;

import java.time.OffsetDateTime;
import java.util.List;

public record ReviewStockImportCommand(
        String supplierName,
        String supplierCnpj,
        String invoiceNumber,
        String invoiceSeries,
        OffsetDateTime issuedAt,
        List<ReviewStockImportLineCommand> items
) {
    public com.undercontroll.domain.model.stockimport.StockImportReview toDomain() {
        return new com.undercontroll.domain.model.stockimport.StockImportReview(
                supplierName,
                supplierCnpj,
                invoiceNumber,
                invoiceSeries,
                issuedAt,
                items == null ? null : items.stream().map(value -> value == null ? null : value.toDomain()).toList());
    }
}
