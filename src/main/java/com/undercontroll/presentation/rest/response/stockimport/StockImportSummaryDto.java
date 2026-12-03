package com.undercontroll.presentation.rest.response.stockimport;

import com.undercontroll.domain.model.stockimport.StockImportSourceType;
import com.undercontroll.domain.model.stockimport.StockImportStage;
import com.undercontroll.domain.model.stockimport.StockImportStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;

public record StockImportSummaryDto(
        Long id,
        StockImportStatus status,
        StockImportStage stage,
        StockImportSourceType sourceType,
        String supplierName,
        String invoiceNumber,
        OffsetDateTime issuedAt,
        BigDecimal total,
        int itemCount,
        Instant createdAt
) {
}
