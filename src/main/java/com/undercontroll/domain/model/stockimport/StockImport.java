package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public record StockImport(
        Long id,
        Integer createdBy,
        StockImportStatus status,
        StockImportStage stage,
        StockImportSourceType sourceType,
        String fileName,
        String mimeType,
        String fileSha256,
        String storageKey,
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
        int attemptCount,
        List<StockImportItem> items,
        Instant createdAt,
        Instant updatedAt,
        Instant confirmedAt
) {

    public StockImport {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
        items = items == null ? List.of() : List.copyOf(items);
    }

    public BigDecimal itemsTotal() {
        BigDecimal sum = null;
        for (StockImportItem item : items) {
            if (item.total() != null) {
                sum = sum == null ? item.total() : sum.add(item.total());
            }
        }
        return sum;
    }

    public static StockImportBuilder builder() {
        return new StockImportBuilder();
    }

    public StockImportBuilder toBuilder() {
        return new StockImportBuilder()
                .id(this.id)
                .createdBy(this.createdBy)
                .status(this.status)
                .stage(this.stage)
                .sourceType(this.sourceType)
                .fileName(this.fileName)
                .mimeType(this.mimeType)
                .fileSha256(this.fileSha256)
                .storageKey(this.storageKey)
                .failureReason(this.failureReason)
                .failureMessage(this.failureMessage)
                .supplierName(this.supplierName)
                .supplierCnpj(this.supplierCnpj)
                .invoiceNumber(this.invoiceNumber)
                .invoiceSeries(this.invoiceSeries)
                .issuedAt(this.issuedAt)
                .accessKey(this.accessKey)
                .total(this.total)
                .warnings(this.warnings)
                .duplicateOfImportId(this.duplicateOfImportId)
                .itemCount(this.itemCount)
                .attemptCount(this.attemptCount)
                .items(this.items)
                .createdAt(this.createdAt)
                .updatedAt(this.updatedAt)
                .confirmedAt(this.confirmedAt);
    }
}
