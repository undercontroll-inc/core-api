package com.undercontroll.presentation.rest.response.analytics;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "BrandHighlight")
public record MarketAnalyticsResponseBrandHighlight(
        String name,
        String slug,
        long productCount,
        Integer bestRank,
        Double avgScore
) {
}
