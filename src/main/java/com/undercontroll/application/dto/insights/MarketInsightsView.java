package com.undercontroll.application.dto.insights;

import java.util.List;

public record MarketInsightsView(
        String state,
        String requestedBucketKey,
        String requestedMonth,
        String snapshotPublishedAt,
        String availableBucketKey,
        String availableMonth,
        String comparisonBucketKey,
        String generatedAt,
        String failureReason,
        MatchCoverageView matchCoverage,
        List<InsightItemView> insights,
        List<RisingProductView> risingProducts,
        List<String> limitations
) {

}
