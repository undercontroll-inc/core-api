package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.List;

public final class StockImportBuilder {
    private Long id;
    private Integer createdBy;
    private StockImportStatus status;
    private StockImportStage stage;
    private StockImportSourceType sourceType;
    private String fileName;
    private String mimeType;
    private String fileSha256;
    private String storageKey;
    private StockImportFailureReason failureReason;
    private String failureMessage;
    private String supplierName;
    private String supplierCnpj;
    private String invoiceNumber;
    private String invoiceSeries;
    private OffsetDateTime issuedAt;
    private String accessKey;
    private BigDecimal total;
    private List<StockImportWarning> warnings;
    private Long duplicateOfImportId;
    private int itemCount;
    private int attemptCount;
    private List<StockImportItem> items;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant confirmedAt;

    StockImportBuilder() {
    }

    public StockImportBuilder id(final Long id) {
        this.id = id;
        return this;
    }

    public StockImportBuilder createdBy(final Integer createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public StockImportBuilder status(final StockImportStatus status) {
        this.status = status;
        return this;
    }

    public StockImportBuilder stage(final StockImportStage stage) {
        this.stage = stage;
        return this;
    }

    public StockImportBuilder sourceType(final StockImportSourceType sourceType) {
        this.sourceType = sourceType;
        return this;
    }

    public StockImportBuilder fileName(final String fileName) {
        this.fileName = fileName;
        return this;
    }

    public StockImportBuilder mimeType(final String mimeType) {
        this.mimeType = mimeType;
        return this;
    }

    public StockImportBuilder fileSha256(final String fileSha256) {
        this.fileSha256 = fileSha256;
        return this;
    }

    public StockImportBuilder storageKey(final String storageKey) {
        this.storageKey = storageKey;
        return this;
    }

    public StockImportBuilder failureReason(final StockImportFailureReason failureReason) {
        this.failureReason = failureReason;
        return this;
    }

    public StockImportBuilder failureMessage(final String failureMessage) {
        this.failureMessage = failureMessage;
        return this;
    }

    public StockImportBuilder supplierName(final String supplierName) {
        this.supplierName = supplierName;
        return this;
    }

    public StockImportBuilder supplierCnpj(final String supplierCnpj) {
        this.supplierCnpj = supplierCnpj;
        return this;
    }

    public StockImportBuilder invoiceNumber(final String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
        return this;
    }

    public StockImportBuilder invoiceSeries(final String invoiceSeries) {
        this.invoiceSeries = invoiceSeries;
        return this;
    }

    public StockImportBuilder issuedAt(final OffsetDateTime issuedAt) {
        this.issuedAt = issuedAt;
        return this;
    }

    public StockImportBuilder accessKey(final String accessKey) {
        this.accessKey = accessKey;
        return this;
    }

    public StockImportBuilder total(final BigDecimal total) {
        this.total = total;
        return this;
    }

    public StockImportBuilder warnings(final List<StockImportWarning> warnings) {
        this.warnings = warnings;
        return this;
    }

    public StockImportBuilder duplicateOfImportId(final Long duplicateOfImportId) {
        this.duplicateOfImportId = duplicateOfImportId;
        return this;
    }

    public StockImportBuilder itemCount(final int itemCount) {
        this.itemCount = itemCount;
        return this;
    }

    public StockImportBuilder attemptCount(final int attemptCount) {
        this.attemptCount = attemptCount;
        return this;
    }

    public StockImportBuilder items(final List<StockImportItem> items) {
        this.items = items;
        return this;
    }

    public StockImportBuilder createdAt(final Instant createdAt) {
        this.createdAt = createdAt;
        return this;
    }

    public StockImportBuilder updatedAt(final Instant updatedAt) {
        this.updatedAt = updatedAt;
        return this;
    }

    public StockImportBuilder confirmedAt(final Instant confirmedAt) {
        this.confirmedAt = confirmedAt;
        return this;
    }

    public StockImport build() {
        return new StockImport(this.id, this.createdBy, this.status, this.stage, this.sourceType, this.fileName, this.mimeType, this.fileSha256, this.storageKey, this.failureReason, this.failureMessage, this.supplierName, this.supplierCnpj, this.invoiceNumber, this.invoiceSeries, this.issuedAt, this.accessKey, this.total, this.warnings, this.duplicateOfImportId, this.itemCount, this.attemptCount, this.items, this.createdAt, this.updatedAt, this.confirmedAt);
    }

    @Override
    public java.lang.String toString() {
        return "StockImportBuilder(id=" + this.id + ", createdBy=" + this.createdBy + ", status=" + this.status + ", stage=" + this.stage + ", sourceType=" + this.sourceType + ", fileName=" + this.fileName + ", mimeType=" + this.mimeType + ", fileSha256=" + this.fileSha256 + ", storageKey=" + this.storageKey + ", failureReason=" + this.failureReason + ", failureMessage=" + this.failureMessage + ", supplierName=" + this.supplierName + ", supplierCnpj=" + this.supplierCnpj + ", invoiceNumber=" + this.invoiceNumber + ", invoiceSeries=" + this.invoiceSeries + ", issuedAt=" + this.issuedAt + ", accessKey=" + this.accessKey + ", total=" + this.total + ", warnings=" + this.warnings + ", duplicateOfImportId=" + this.duplicateOfImportId + ", itemCount=" + this.itemCount + ", attemptCount=" + this.attemptCount + ", items=" + this.items + ", createdAt=" + this.createdAt + ", updatedAt=" + this.updatedAt + ", confirmedAt=" + this.confirmedAt + ")";
    }
}
