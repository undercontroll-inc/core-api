package com.undercontroll.domain.model.stockimport;

import java.util.List;

public record ComponentMatch(
        StockImportMatchType type,
        Integer componentId,
        double confidence,
        List<MatchCandidate> candidates
) {

    public static ComponentMatch none(List<MatchCandidate> candidates) {
        return new ComponentMatch(StockImportMatchType.NONE, null, 0.0, candidates);
    }
}
