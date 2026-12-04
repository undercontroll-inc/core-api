package com.undercontroll.application.dto.analytics;

import java.util.List;

public record GetMarketAnalyticsResult(
        String bucketKey,
        long totalProducts,
        long brandsAnalyzed,
        List<GetMarketAnalyticsBrandHighlight> topBrands,
        List<GetMarketAnalyticsCategoryHighlight> topCategories
) {
    public static GetMarketAnalyticsResult empty() {
        return new GetMarketAnalyticsResult(null, 0L, 0L, List.of(), List.of());
    }
}
