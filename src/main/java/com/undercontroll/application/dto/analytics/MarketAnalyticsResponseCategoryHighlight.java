package com.undercontroll.application.dto.analytics;

public record MarketAnalyticsResponseCategoryHighlight(
        String domainId,
        String name,
        long productCount,
        Double avgScore,
        Long risingCount
) {
}
