package com.undercontroll.application.dto.analytics;

public record GetMarketAnalyticsCategoryHighlight(String domainId, String name, long productCount, Double avgScore, Long risingCount) {
}
