package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.stockimport.StockImportFailureReason;
import com.undercontroll.domain.model.stockimport.StockImportSourceType;
import com.undercontroll.domain.model.stockimport.StockImportStage;
import com.undercontroll.domain.model.stockimport.StockImportStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class StockImportJpaEntityBuilder {
    private Long id;
    private Integer createdBy;
    private StockImportStatus status;
    private StockImportStage stage;
    private StockImportSourceType sourceType;
    private String fileName;
    private String mimeType;
    private String fileSha256;
    private String storageKey;
    private Instant filePurgedAt;
    private StockImportFailureReason failureReason;
    private String failureMessage;
    private String supplierName;
    private String supplierCnpj;
    private String invoiceNumber;
    private String invoiceSeries;
    private OffsetDateTime issuedAt;
    private String accessKey;
    private BigDecimal total;
    private String warnings;
    private Long duplicateOfImportId;
    private int itemCount;
    private int attemptCount;
    private String leaseOwner;
    private Instant leaseUntil;
    private Instant nextRunAt;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant confirmedAt;
    private Instant finishedAt;
    @Setter(AccessLevel.NONE)
    private List<StockImportItemJpaEntity> items;
    @Setter(AccessLevel.NONE)
    private boolean itemsSet;

    StockImportJpaEntityBuilder() {}

    public StockImportJpaEntityBuilder items(List<StockImportItemJpaEntity> value) {
        items = value;
        itemsSet = true;
        return this;
    }

    public StockImportJpaEntity build() {
        return new StockImportJpaEntity(
                id,
                createdBy,
                status,
                stage,
                sourceType,
                fileName,
                mimeType,
                fileSha256,
                storageKey,
                filePurgedAt,
                failureReason,
                failureMessage,
                supplierName,
                supplierCnpj,
                invoiceNumber,
                invoiceSeries,
                issuedAt,
                accessKey,
                total,
                warnings,
                duplicateOfImportId,
                itemCount,
                attemptCount,
                leaseOwner,
                leaseUntil,
                nextRunAt,
                createdAt,
                updatedAt,
                confirmedAt,
                finishedAt,
                itemsSet ? items : new ArrayList<>());
    }
}
