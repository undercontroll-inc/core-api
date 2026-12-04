package com.undercontroll.infrastructure.persistence.entity;

import com.undercontroll.domain.model.stockimport.StockImportItemAction;
import com.undercontroll.domain.model.stockimport.StockImportMatchType;
import java.math.BigDecimal;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Accessors(fluent = true, chain = true)
public final class StockImportItemJpaEntityBuilder {
    private Long id;
    private StockImportJpaEntity stockImport;
    private int lineNumber;
    private String supplierCode;
    private String description;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal total;
    private double confidence;
    private String warnings;
    private StockImportMatchType matchType;
    private Integer matchedComponentId;
    private double matchConfidence;
    private String candidates;
    private StockImportItemAction action;
    private Integer componentId;
    private boolean updatePrice;
    private String newName;
    private String newBrand;
    private String newCategory;
    private String newDescription;
    private Integer resultComponentId;
    private Boolean resultCreated;
    private Long resultPreviousQuantity;
    private Long resultNewQuantity;

    StockImportItemJpaEntityBuilder() {}

    public StockImportItemJpaEntity build() {
        return new StockImportItemJpaEntity(
                id,
                stockImport,
                lineNumber,
                supplierCode,
                description,
                quantity,
                unit,
                unitPrice,
                total,
                confidence,
                warnings,
                matchType,
                matchedComponentId,
                matchConfidence,
                candidates,
                action,
                componentId,
                updatePrice,
                newName,
                newBrand,
                newCategory,
                newDescription,
                resultComponentId,
                resultCreated,
                resultPreviousQuantity,
                resultNewQuantity);
    }
}
