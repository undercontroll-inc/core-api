package com.undercontroll.presentation.rest.response.analytics;



public record MarketAnalyticsResponseBrandHighlight(
        String name,
        String slug,
        long productCount,
        Integer bestRank,
        Double avgScore
) {
}
