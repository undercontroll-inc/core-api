package com.undercontroll.domain.service.insight;

import com.undercontroll.domain.model.market.MarketCategorySummary;
import com.undercontroll.domain.service.market.RepairCatalogIndex;
import com.undercontroll.domain.service.market.RepairCatalogMatcher;
import java.util.Map;
import java.util.stream.Collectors;
import com.undercontroll.domain.model.insight.InsightMarketData;

final class InsightCandidateGeneratorContext {

    final InsightMarketData data;
    final RepairCatalogIndex index;
    private final Map<String, String> categoryNames;

    InsightCandidateGeneratorContext(InsightMarketData data) {
        this.data = data;
        this.index = RepairCatalogMatcher.index(data.catalog());
        this.categoryNames = data.categories().stream()
                .filter(row -> row.domainId() != null && row.categoryName() != null)
                .collect(Collectors.toMap(MarketCategorySummary::domainId, MarketCategorySummary::categoryName,
                        (first, second) -> first));
    }

    String bucketKey() {
        return data.bucketKey();
    }

    String categoryName(String domainId, String fallback) {
        return categoryNames.getOrDefault(domainId, fallback);
    }
}
