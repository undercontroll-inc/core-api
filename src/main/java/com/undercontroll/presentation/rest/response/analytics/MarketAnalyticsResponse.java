package com.undercontroll.presentation.rest.response.analytics;

import java.util.List;

public record MarketAnalyticsResponse(
        String bucketKey,
        long totalProducts,
        long brandsAnalyzed,
        List<MarketAnalyticsResponseBrandHighlight> topBrands,
        List<MarketAnalyticsResponseCategoryHighlight> topCategories
) {
    public static MarketAnalyticsResponse empty() {
        return new MarketAnalyticsResponse(null, 0L, 0L, List.of(), List.of());
    }

}
