package com.undercontroll.application.dto.stockimport;

import java.math.BigDecimal;
import java.util.List;

public record StockImportLineResult(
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
        List<MatchCandidateResult> candidates,
        StockImportItemAction action,
        Integer componentId,
        boolean updatePrice,
        NewComponentCommand newComponent,
        ComponentStockResult result
) {
    public static StockImportLineResult fromDomain(com.undercontroll.domain.model.stockimport.StockImportItem source) {
        if (source == null) return null;
        return new StockImportLineResult(
                source.id(),
                source.lineNumber(),
                source.supplierCode(),
                source.description(),
                source.quantity(),
                source.unit(),
                source.unitPrice(),
                source.total(),
                source.confidence(),
                source.warnings() == null ? null : source.warnings().stream().map(StockImportItemWarning::fromDomain).toList(),
                StockImportMatchType.fromDomain(source.matchType()),
                source.matchedComponentId(),
                source.matchConfidence(),
                source.candidates() == null ? null : source.candidates().stream().map(MatchCandidateResult::fromDomain).toList(),
                StockImportItemAction.fromDomain(source.action()),
                source.componentId(),
                source.updatePrice(),
                NewComponentCommand.fromDomain(source.newComponent()),
                ComponentStockResult.fromDomain(source.result()));
    }
}
