package com.undercontroll.presentation.rest.response.analytics;



public record MarketAnalyticsResponseCategoryHighlight(
        String domainId,
        String name,
        long productCount,
        Double avgScore,
        Long risingCount
) {
}
