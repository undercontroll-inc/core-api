package com.undercontroll.domain.model.stockimport;

import java.time.OffsetDateTime;
import java.util.List;

public record StockImportReview(
        String supplierName,
        String supplierCnpj,
        String invoiceNumber,
        String invoiceSeries,
        OffsetDateTime issuedAt,
        List<StockImportReviewItem> items
) {

}
