package com.undercontroll.infrastructure.persistence.entity;

import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class StockImportFileJpaEntityBuilder {
    private Long importId;
    private byte[] content;

    StockImportFileJpaEntityBuilder() {}

    public StockImportFileJpaEntity build() {
        return new StockImportFileJpaEntity(
                importId,
                content);
    }
}
