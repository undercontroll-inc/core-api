package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;
import java.util.List;

public final class StockImportItemBuilder {
    private Long id;
    private int lineNumber;
    private String supplierCode;
    private String description;
    private BigDecimal quantity;
    private String unit;
    private BigDecimal unitPrice;
    private BigDecimal total;
    private double confidence;
    private List<StockImportItemWarning> warnings;
    private StockImportMatchType matchType;
    private Integer matchedComponentId;
    private double matchConfidence;
    private List<MatchCandidate> candidates;
    private StockImportItemAction action;
    private Integer componentId;
    private boolean updatePrice;
    private NewComponentSpec newComponent;
    private ItemResult result;

    StockImportItemBuilder() {
    }

    public StockImportItemBuilder id(final Long id) {
        this.id = id;
        return this;
    }

    public StockImportItemBuilder lineNumber(final int lineNumber) {
        this.lineNumber = lineNumber;
        return this;
    }

    public StockImportItemBuilder supplierCode(final String supplierCode) {
        this.supplierCode = supplierCode;
        return this;
    }

    public StockImportItemBuilder description(final String description) {
        this.description = description;
        return this;
    }

    public StockImportItemBuilder quantity(final BigDecimal quantity) {
        this.quantity = quantity;
        return this;
    }

    public StockImportItemBuilder unit(final String unit) {
        this.unit = unit;
        return this;
    }

    public StockImportItemBuilder unitPrice(final BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
        return this;
    }

    public StockImportItemBuilder total(final BigDecimal total) {
        this.total = total;
        return this;
    }

    public StockImportItemBuilder confidence(final double confidence) {
        this.confidence = confidence;
        return this;
    }

    public StockImportItemBuilder warnings(final List<StockImportItemWarning> warnings) {
        this.warnings = warnings;
        return this;
    }

    public StockImportItemBuilder matchType(final StockImportMatchType matchType) {
        this.matchType = matchType;
        return this;
    }

    public StockImportItemBuilder matchedComponentId(final Integer matchedComponentId) {
        this.matchedComponentId = matchedComponentId;
        return this;
    }

    public StockImportItemBuilder matchConfidence(final double matchConfidence) {
        this.matchConfidence = matchConfidence;
        return this;
    }

    public StockImportItemBuilder candidates(final List<MatchCandidate> candidates) {
        this.candidates = candidates;
        return this;
    }

    public StockImportItemBuilder action(final StockImportItemAction action) {
        this.action = action;
        return this;
    }

    public StockImportItemBuilder componentId(final Integer componentId) {
        this.componentId = componentId;
        return this;
    }

    public StockImportItemBuilder updatePrice(final boolean updatePrice) {
        this.updatePrice = updatePrice;
        return this;
    }

    public StockImportItemBuilder newComponent(final NewComponentSpec newComponent) {
        this.newComponent = newComponent;
        return this;
    }

    public StockImportItemBuilder result(final ItemResult result) {
        this.result = result;
        return this;
    }

    public StockImportItem build() {
        return new StockImportItem(this.id, this.lineNumber, this.supplierCode, this.description, this.quantity, this.unit, this.unitPrice, this.total, this.confidence, this.warnings, this.matchType, this.matchedComponentId, this.matchConfidence, this.candidates, this.action, this.componentId, this.updatePrice, this.newComponent, this.result);
    }

    @Override
    public java.lang.String toString() {
        return "StockImportItemBuilder(id=" + this.id + ", lineNumber=" + this.lineNumber + ", supplierCode=" + this.supplierCode + ", description=" + this.description + ", quantity=" + this.quantity + ", unit=" + this.unit + ", unitPrice=" + this.unitPrice + ", total=" + this.total + ", confidence=" + this.confidence + ", warnings=" + this.warnings + ", matchType=" + this.matchType + ", matchedComponentId=" + this.matchedComponentId + ", matchConfidence=" + this.matchConfidence + ", candidates=" + this.candidates + ", action=" + this.action + ", componentId=" + this.componentId + ", updatePrice=" + this.updatePrice + ", newComponent=" + this.newComponent + ", result=" + this.result + ")";
    }
}
