package com.undercontroll.presentation.rest.response.analytics;

import io.swagger.v3.oas.annotations.media.Schema;



@Schema(name = "CategoryHighlight")
public record MarketAnalyticsResponseCategoryHighlight(
        String domainId,
        String name,
        long productCount,
        Double avgScore,
        Long risingCount
) {
}
