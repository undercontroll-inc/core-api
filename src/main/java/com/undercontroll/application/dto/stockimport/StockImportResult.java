package com.undercontroll.application.dto.stockimport;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public record StockImportResult(
        Long id,
        StockImportStatus status,
        StockImportStage stage,
        StockImportSourceType sourceType,
        String fileName,
        StockImportFailureReason failureReason,
        String failureMessage,
        String supplierName,
        String supplierCnpj,
        String invoiceNumber,
        String invoiceSeries,
        OffsetDateTime issuedAt,
        String accessKey,
        BigDecimal total,
        List<StockImportWarning> warnings,
        Long duplicateOfImportId,
        int itemCount,
        List<StockImportLineResult> items,
        Instant createdAt,
        Instant updatedAt,
        Instant confirmedAt,
        BigDecimal itemsTotal
) {
    public static StockImportResult fromDomain(com.undercontroll.domain.model.stockimport.StockImport source) {
        if (source == null) return null;
        return new StockImportResult(
                source.id(),
                StockImportStatus.fromDomain(source.status()),
                StockImportStage.fromDomain(source.stage()),
                StockImportSourceType.fromDomain(source.sourceType()),
                source.fileName(),
                StockImportFailureReason.fromDomain(source.failureReason()),
                source.failureMessage(),
                source.supplierName(),
                source.supplierCnpj(),
                source.invoiceNumber(),
                source.invoiceSeries(),
                source.issuedAt(),
                source.accessKey(),
                source.total(),
                source.warnings() == null ? null : source.warnings().stream().map(StockImportWarning::fromDomain).toList(),
                source.duplicateOfImportId(),
                source.itemCount(),
                source.items() == null ? null : source.items().stream().map(StockImportLineResult::fromDomain).toList(),
                source.createdAt(),
                source.updatedAt(),
                source.confirmedAt(),
                source.itemsTotal());
    }
}
