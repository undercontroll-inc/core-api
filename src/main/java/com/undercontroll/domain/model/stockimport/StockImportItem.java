package com.undercontroll.domain.model.stockimport;

import java.math.BigDecimal;
import java.util.List;

public record StockImportItem(
        Long id,
        int lineNumber,
        String supplierCode,
        String description,
        BigDecimal quantity,
        String unit,
        BigDecimal unitPrice,
        BigDecimal total,
        double confidence,
        List<StockImportItemWarning> warnings,
        StockImportMatchType matchType,
        Integer matchedComponentId,
        double matchConfidence,
        List<MatchCandidate> candidates,
        StockImportItemAction action,
        Integer componentId,
        boolean updatePrice,
        NewComponentSpec newComponent,
        ItemResult result
) {

    public StockImportItem {
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
        candidates = candidates == null ? List.of() : List.copyOf(candidates);
        matchType = matchType == null ? StockImportMatchType.NONE : matchType;
    }

    public static StockImportItemBuilder builder() {
        return new StockImportItemBuilder();
    }

    public StockImportItemBuilder toBuilder() {
        return new StockImportItemBuilder()
                .id(this.id)
                .lineNumber(this.lineNumber)
                .supplierCode(this.supplierCode)
                .description(this.description)
                .quantity(this.quantity)
                .unit(this.unit)
                .unitPrice(this.unitPrice)
                .total(this.total)
                .confidence(this.confidence)
                .warnings(this.warnings)
                .matchType(this.matchType)
                .matchedComponentId(this.matchedComponentId)
                .matchConfidence(this.matchConfidence)
                .candidates(this.candidates)
                .action(this.action)
                .componentId(this.componentId)
                .updatePrice(this.updatePrice)
                .newComponent(this.newComponent)
                .result(this.result);
    }
}
