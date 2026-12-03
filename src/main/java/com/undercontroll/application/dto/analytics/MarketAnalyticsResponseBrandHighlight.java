package com.undercontroll.application.dto.analytics;

public record MarketAnalyticsResponseBrandHighlight(
        String name,
        String slug,
        long productCount,
        Integer bestRank,
        Double avgScore
) {
}
